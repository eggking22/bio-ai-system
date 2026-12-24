package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.accounts.objects.AccountRole
import services.accounts.objects.apiTypes.LoginProfile
import services.accounts.tables.AccountTable
import services.exams.utils.ExamAccess
/** 教师发布时可选的学生账号，只返回公开资料。 */
final case class ListExamStudentsMessage(teacher:Long) extends APIMessage[List[LoginProfile]]:
  def plan(c:Connection):IO[List[LoginProfile]]=ExamAccess.role(c,teacher,AccountRole.Teacher) *> AccountTable.profiles(c).map(_.filter(_.role==AccountRole.Student))
