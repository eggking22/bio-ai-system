package services.exams.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.accounts.objects.AccountRole
import services.accounts.tables.AccountTable
import services.exams.objects.*
import services.exams.tables.*
import services.exams.utils.ExamAccess
import services.questions.tables.QuestionTable
import services.questions.objects.classification.ReviewStatus
/** 显式发布与分配同事务。发布前复核审批及快照；撤回后不能再次发布。 */
final case class PublishExamMessage(teacher:Long,examId:Long,allStudents:Boolean,studentIds:List[Long],allowRepeat:Boolean,deadline:Option[Instant]) extends APIMessage[Exam]:
  def plan(c:Connection):IO[Exam]=for
    _ <- ExamTable.lock(c,examId)
    e <- ExamAccess.teacher(c,teacher,examId)
    students <- AccountTable.profiles(c)
    qs <- ExamQuestionTable.list(c,examId)
    _ <- qs.sortBy(_.questionId.value).traverse_(q=>QuestionTable.lock(c,q.questionId))
    bank <- QuestionTable.list(c)
    now=Instant.now
    _ <- IO {
      require(e.status==ExamStatus.Draft,"仅草稿可发布；撤回为终态")
      require(deadline.forall(_.isAfter(now)),"截止时间必须晚于当前时间")
      require((allStudents && studentIds.isEmpty) || (!allStudents && studentIds.nonEmpty),"全体与指定学生分配必须二选一")
      require(studentIds.forall(id=>students.exists(p=>p.id==id && p.role==AccountRole.Student)),"指定学生不存在或不是学生账号")
      require(qs.nonEmpty,"空试卷不可发布")
      require(qs.forall(s=>bank.exists(q=>q.id==s.questionId && q.reviewStatus==ReviewStatus.Approved && q.content==s.snapshot)),"所有题目须审核通过且与快照一致；变化的题目请重新组卷")
    }
    published=e.copy(status=ExamStatus.Published,publication=Some(ExamPublication(allStudents,studentIds.distinct,allowRepeat,deadline,now)))
    _ <- ExamTable.update(c,published)
    _ <- studentIds.distinct.traverse_(ExamTable.assign(c,examId,_))
  yield published
