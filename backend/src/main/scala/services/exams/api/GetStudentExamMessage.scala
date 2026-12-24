package services.exams.api
import cats.effect.IO
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.exams.objects.apiTypes.*
import services.exams.tables.*
import services.exams.utils.ExamAccess
/** 不序列化完整领域试题，防止答案和解析在作答前泄漏。 */
final case class GetStudentExamMessage(student:Long,examId:Long) extends APIMessage[StudentExamView]:
  def plan(c:Connection):IO[StudentExamView]=for
    e <- ExamAccess.student(c,student,examId)
    qs <- ExamQuestionTable.list(c,examId)
    attempts <- ExamAttemptTable.list(c,examId,student)
    p=e.publication.get
  yield StudentExamView(e.id.value,e.name,e.description,p.deadline,p.allowRepeat,attempts.size,p.deadline.forall(_.isAfter(Instant.now)) && (p.allowRepeat || attempts.isEmpty),qs.map(q=>StudentExamQuestion(q.questionId.value,q.order,q.score,q.snapshot.body.statement)))
