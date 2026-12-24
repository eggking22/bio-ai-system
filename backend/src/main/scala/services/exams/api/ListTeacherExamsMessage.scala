package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.exams.objects.Exam
import services.exams.tables.ExamTable
import services.exams.utils.ExamAccess
import services.accounts.objects.AccountRole
/** 只列出当前教师创建的试卷。 */
final case class ListTeacherExamsMessage(teacher:Long) extends APIMessage[List[Exam]]:
  def plan(c:Connection):IO[List[Exam]]=ExamAccess.role(c,teacher,AccountRole.Teacher) *> ExamTable.list(c).map(_.filter(_.ownerId==teacher))
