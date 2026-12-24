package services.exams.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.accounts.objects.AccountRole
import services.exams.objects.*
import services.exams.objects.apiTypes.ExamDetail
import services.exams.tables.*
import services.exams.utils.ExamAccess
import services.questions.tables.QuestionTable
import services.questions.objects.classification.ReviewStatus
import services.knowledge.tables.QuestionNodeTable
/** 创建固定快照；本消息由一个事务执行主表、关联和快照写入。 */
final case class SaveExamDraftMessage(teacher:Long,name:String,description:Option[String],spec:ExamSpec,items:List[ExamDraftItem]) extends APIMessage[ExamDetail]:
  def plan(c:Connection):IO[ExamDetail]=for
    _ <- ExamAccess.role(c,teacher,AccountRole.Teacher)
    _ <- IO {
      require(name.trim.nonEmpty && name.length<=200,"试卷名称需为 1–200 字")
      require(description.forall(_.length<=2000),"说明不能超过 2000 字")
      require(items.nonEmpty && items.size<=100,"请保留 1–100 道题")
      require(items.map(_.questionId).distinct.size==items.size,"不可重复选择同一题")
      require(items.forall(i=>i.score>0 && i.score<=1000 && i.score.scale<=2),"分值须为正数、不超过 1000，最多两位小数")
    }
    all <- QuestionTable.list(c)
    links <- QuestionNodeTable.assignments(c)
    id=ExamId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000000L,9000000000000000L))
    snapshots <- IO {
      val chosen=items.zipWithIndex.map { (item,index) =>
        val q=all.find(_.id==item.questionId).getOrElse(throw new IllegalArgumentException("题目不存在"))
        require(q.reviewStatus!=ReviewStatus.Rejected,"已拒绝题目不可保存到试卷")
        require(q.content==item.expectedContent,"题目已发生变化，请重新抽取并审核")
        ExamQuestion(id,q.id,index+1,item.score,q.content,links.collect{case (qid,node) if qid==q.id.value=>node}.distinct)
      }
      require(chosen.map(_.snapshot.body.statement.replaceAll("\\s+","").toLowerCase(java.util.Locale.ROOT)).distinct.size==chosen.size,"题干重复，请移除重复题")
      chosen
    }
    exam=Exam(id,name.trim,description,Some(spec),Instant.now,teacher,ExamStatus.Draft,None)
    _ <- ExamTable.insert(c,exam)
    _ <- snapshots.traverse_(ExamQuestionTable.insert(c,_))
  yield ExamDetail(exam,snapshots)
