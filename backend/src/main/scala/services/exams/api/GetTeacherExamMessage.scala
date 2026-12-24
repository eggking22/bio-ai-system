package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.exams.objects.apiTypes.ExamDetail
import services.exams.tables.ExamQuestionTable
import services.exams.utils.ExamAccess
/** 教师读取自己的固定试卷快照。 */
final case class GetTeacherExamMessage(teacher:Long,examId:Long) extends APIMessage[ExamDetail]:
  def plan(c:Connection):IO[ExamDetail]=for
    e <- ExamAccess.teacher(c,teacher,examId)
    qs <- ExamQuestionTable.list(c,examId)
  yield ExamDetail(e,qs)
