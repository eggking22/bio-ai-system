import cats.effect.{IO,IOApp}
import cats.syntax.all.*
import java.time.Instant
import java.sql.Connection
import io.circe.syntax.*
import services.system.database.*
import services.accounts.tables.*
import services.accounts.objects.AccountRole
import services.exams.api.*
import services.exams.objects.*
import services.exams.tables.*
import services.questions.tables.*
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.knowledge.tables.*
import services.knowledge.objects.*
import services.learning.tables.*
import services.review.api.ReviewQuestionMessage
import services.review.objects.ReviewAction

/** 隔离内存库集成测试；不修改开发库、账号或教师题目。 */
object ExamWorkflowSmoke extends IOApp.Simple:
  // 下列直接 SQL 仅用于测试故障注入/模拟题库后续编辑，不属于生产 API。
  private def count(c:Connection,table:String):IO[Int]=IO.blocking {
    require(Set("answer_records","review_logs").contains(table))
    val s=c.createStatement();try {val r=s.executeQuery("SELECT COUNT(*) FROM "+table);try {r.next();r.getInt(1)} finally r.close()} finally s.close()
  }
  private def editFixture(c:Connection):IO[Unit]=IO.blocking {
    val p=c.prepareStatement("UPDATE questions SET statement=?,answer=? WHERE id=1")
    try {p.setString(1,"已修改的题干");p.setBoolean(2,false);p.executeUpdate();()} finally p.close()
  }
  def run:IO[Unit]=DatabaseSession.resource(DatabaseConfig("jdbc:sqlite::memory:","","","org.sqlite.JDBC")).use { db =>
    val spec=ExamSpec(Nil,Some(Difficulty.Easy),10,Some(ReviewStatus.Approved),None,false)
    def question(id:Long,text:String,answer:Boolean,status:ReviewStatus=ReviewStatus.Approved,source:QuestionSource=QuestionSource.Manual)=Question(QuestionId(id),QuestionContent(QuestionBody(text,answer),Some("测试解析")),QuestionProvenance(source,None,None,None,Nil),status,Instant.EPOCH,None)
    val q1=question(1,"细胞膜具有选择透过性。",true)
    val q2=question(2,"所有细胞都具有细胞壁。",false)
    val pending=question(4,"酶通常能降低反应活化能。",true,ReviewStatus.Pending)
    val items=List(ExamDraftItem(q1.id,BigDecimal(2),q1.content),ExamDraftItem(q2.id,BigDecimal(3),q2.content))
    for
      seed <- SeedData.load
      _ <- db.transaction(c=>DatabaseInitializer.questionBank(c) *> AccountTableInitializer.initialize(c) *> NodeTableInitializer.initialize(c,seed.nodes) *> InitializeExamsMessage().plan(c))
      _ <- db.transaction(c=>List((1L,"s1",AccountRole.Student),(2L,"t1",AccountRole.Teacher),(3L,"s2",AccountRole.Student),(4L,"t2",AccountRole.Teacher)).traverse_((id,name,role)=>AccountTable.seed(c,id,name,role,"unused-test-hash")))
      node <- db.read(NodeTable.list).map(_.head.id)
      _ <- db.transaction(c=>List(q1,q2,question(3,"细胞膜  具有选择透过性。",true),pending,question(5,"测试拒绝题。",false,ReviewStatus.Rejected),question(6,"真题测试陈述。",true,ReviewStatus.Approved,QuestionSource.RealExam)).traverse_(QuestionTable.insert(c,_)) *> List(q1,q2).traverse_(q=>QuestionNodeTable.insert(c,QuestionNode(q.id,NodeId(node),ClassificationConfidence.High))))
      preview <- db.transaction(c=>GenerateExamMessage(2,spec).plan(c))
      _ <- IO(assert(preview.actual==2 && preview.message.nonEmpty,"数量不足与题干去重"))
      forbidden <- db.transaction(c=>GenerateExamMessage(1,spec).plan(c)).attempt
      _ <- IO(assert(forbidden.isLeft))
      draft <- db.transaction(c=>SaveExamDraftMessage(2,"测试快照",None,spec,items).plan(c))
      hidden <- db.transaction(c=>ListStudentExamsMessage(1).plan(c))
      direct <- db.transaction(c=>GetStudentExamMessage(1,draft.exam.id.value).plan(c)).attempt
      foreignTeacher <- db.transaction(c=>GetTeacherExamMessage(4,draft.exam.id.value).plan(c)).attempt
      _ <- IO(assert(hidden.isEmpty && direct.isLeft && foreignTeacher.isLeft))
      rollbackDraft <- db.transaction(c=>SaveExamDraftMessage(2,"回滚草稿",None,spec,items).plan(c) *> IO.raiseError[Unit](new RuntimeException("inject"))).attempt
      drafts <- db.read(ExamTable.list)
      _ <- IO(assert(rollbackDraft.isLeft && drafts.size==1,"保存草稿整体回滚"))
      pendingDraft <- db.transaction(c=>SaveExamDraftMessage(2,"待审核草稿",None,spec,List(ExamDraftItem(pending.id,1,pending.content))).plan(c))
      rejectPublish <- db.transaction(c=>PublishExamMessage(2,pendingDraft.exam.id.value,true,Nil,false,None).plan(c)).attempt
      _ <- IO(assert(rejectPublish.isLeft,"待审核不可发布"))
      review <- db.transaction(c=>ReviewQuestionMessage(2,pending.id,ReviewAction.Approve,pending.content,None).plan(c))
      logs <- db.read(c=>count(c,"review_logs"))
      _ <- IO(assert(review.after.reviewStatus==ReviewStatus.Approved && logs==1))
      _ <- verifyPublished(db,spec,draft,node,q1,q2)
    yield ()
  }
  private def verifyPublished(db:DatabaseSession,spec:ExamSpec,draft:services.exams.objects.apiTypes.ExamDetail,node:String,q1:Question,q2:Question):IO[Unit]=
    for
      rolledPublish <- db.transaction(c=>PublishExamMessage(2,draft.exam.id.value,false,List(1),false,None).plan(c) *> IO.raiseError[Unit](new RuntimeException("inject"))).attempt
      stillDraft <- db.read(c=>ExamTable.find(c,draft.exam.id.value))
      noAssignments <- db.read(c=>ExamTable.recipients(c,draft.exam.id.value))
      _ <- IO(assert(rolledPublish.isLeft && stillDraft.status==ExamStatus.Draft && noAssignments.isEmpty,"发布与分发同事务回滚"))
      _ <- db.transaction(c=>PublishExamMessage(2,draft.exam.id.value,false,List(1),false,None).plan(c))
      excluded <- db.transaction(c=>GetStudentExamMessage(3,draft.exam.id.value).plan(c)).attempt
      _ <- IO(assert(excluded.isLeft))
      _ <- db.transaction(editFixture)
      view <- db.transaction(c=>GetStudentExamMessage(1,draft.exam.id.value).plan(c))
      _ <- IO(assert(view.questions.head.statement==q1.content.body.statement && !view.asJson.noSpaces.contains("answer") && !view.asJson.noSpaces.contains("explanation"),"固定快照且作答前不泄漏答案"))
      invalid <- db.transaction(c=>SubmitExamMessage(1,draft.exam.id.value,"invalid-answer-key",List(ExamAnswer(1,false))).plan(c)).attempt
      _ <- IO(assert(invalid.isLeft))
      attempt <- db.transaction(c=>SubmitExamMessage(1,draft.exam.id.value,"stable-submission-key",List(ExamAnswer(1,false),ExamAnswer(2,false))).plan(c))
      duplicate <- db.transaction(c=>SubmitExamMessage(1,draft.exam.id.value,"stable-submission-key",List(ExamAnswer(1,false),ExamAnswer(2,false))).plan(c))
      countAfter <- db.read(c=>count(c,"answer_records"))
      mastery <- db.read(c=>NodeMasteryTable.find(c,1,node))
      wrong <- db.read(c=>WrongBookItemTable.find(c,1,1))
      _ <- IO(assert(attempt.id==duplicate.id && attempt.score==3 && countAfter==2 && mastery.exists(m=>m.attempts==2 && m.correctCount==1) && wrong.exists(!_.resolved),"幂等、快照判分、掌握度、错题"))
      retry <- db.transaction(c=>SubmitExamMessage(1,draft.exam.id.value,"new-submission-key",List(ExamAnswer(1,true),ExamAnswer(2,false))).plan(c)).attempt
      _ <- IO(assert(retry.isLeft,"禁止重复作答"))
      _ <- db.transaction(c=>WithdrawExamMessage(2,draft.exam.id.value).plan(c))
      revoked <- db.transaction(c=>GetStudentExamMessage(1,draft.exam.id.value).plan(c)).attempt
      _ <- IO(assert(revoked.isLeft))
      _ <- verifyRepeat(db,spec,q2,node)
    yield ()
  private def verifyRepeat(db:DatabaseSession,spec:ExamSpec,q2:Question,node:String):IO[Unit]=
    for
      again <- db.transaction(c=>SaveExamDraftMessage(2,"可重复试卷",None,spec,List(ExamDraftItem(q2.id,5,q2.content))).plan(c))
      published <- db.transaction(c=>PublishExamMessage(2,again.exam.id.value,true,Nil,true,None).plan(c))
      visible <- db.transaction(c=>ListStudentExamsMessage(3).plan(c))
      _ <- IO(assert(visible.exists(_.id==again.exam.id.value)))
      before <- db.read(c=>count(c,"answer_records"))
      rollbackAttempt <- db.transaction(c=>SubmitExamMessage(3,again.exam.id.value,"rollback-submit-key",List(ExamAnswer(2,true))).plan(c) *> IO.raiseError[Unit](new RuntimeException("inject"))).attempt
      after <- db.read(c=>count(c,"answer_records"))
      emptyAttempts <- db.read(c=>ExamAttemptTable.list(c,again.exam.id.value,3))
      emptyWrong <- db.read(c=>WrongBookItemTable.find(c,3,2))
      emptyMastery <- db.read(c=>NodeMasteryTable.find(c,3,node))
      _ <- IO(assert(rollbackAttempt.isLeft && before==after && emptyAttempts.isEmpty && emptyWrong.isEmpty && emptyMastery.isEmpty,"提交所有副作用统一回滚"))
      _ <- db.transaction(c=>SubmitExamMessage(3,again.exam.id.value,"repeat-answer-key-1",List(ExamAnswer(2,true))).plan(c))
      _ <- db.transaction(c=>SubmitExamMessage(3,again.exam.id.value,"repeat-answer-key-2",List(ExamAnswer(2,false))).plan(c))
      resolved <- db.read(c=>WrongBookItemTable.find(c,3,2))
      _ <- IO(assert(resolved.exists(w=>w.resolved && w.errorCount==1 && w.reattemptCount==1)))
      _ <- db.transaction(c=>ExamTable.update(c,published.copy(publication=published.publication.map(_.copy(deadline=Some(Instant.EPOCH))))))
      expired <- db.transaction(c=>SubmitExamMessage(3,again.exam.id.value,"expired-answer-key",List(ExamAnswer(2,false))).plan(c)).attempt
      _ <- IO(assert(expired.isLeft,"截止后拒绝提交"))
      raceDraft <- db.transaction(c=>SaveExamDraftMessage(2,"并发测试",None,spec,List(ExamDraftItem(q2.id,1,q2.content))).plan(c))
      _ <- db.transaction(c=>PublishExamMessage(2,raceDraft.exam.id.value,true,Nil,false,None).plan(c))
      race <- (db.transaction(c=>SubmitExamMessage(3,raceDraft.exam.id.value,"concurrent-submit-1",List(ExamAnswer(2,false))).plan(c)).attempt,db.transaction(c=>SubmitExamMessage(3,raceDraft.exam.id.value,"concurrent-submit-2",List(ExamAnswer(2,false))).plan(c)).attempt).parTupled
      _ <- IO(assert(List(race._1,race._2).count(_.isRight)==1,"并发只允许一次成功"))
      _ <- IO.println("ExamWorkflowSmoke passed: dedup/shortage, roles, drafts, snapshots, review logs, recipients, idempotency, scoring, mastery/wrongbook, repeat/deadline/withdrawal, transaction rollback")
    yield ()
