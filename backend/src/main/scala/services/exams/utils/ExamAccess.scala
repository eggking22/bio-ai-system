package services.exams.utils
import cats.effect.IO
import java.sql.Connection
import services.accounts.tables.AccountTable
import services.accounts.objects.AccountRole
import services.accounts.objects.apiTypes.LoginProfile
import services.exams.objects.*
import services.exams.tables.ExamTable
import services.system.api.ForbiddenException
object ExamAccess:
  private[exams] def role(c:Connection,id:Long,expected:AccountRole):IO[LoginProfile]=AccountTable.profiles(c).flatMap(xs=>IO.fromOption(xs.find(p=>p.id==id && p.role==expected))(new ForbiddenException("账户没有此操作权限")))
  private[exams] def teacher(c:Connection,id:Long,exam:Long):IO[Exam]=role(c,id,AccountRole.Teacher) *> ExamTable.find(c,exam).flatTap(e=>IO.raiseUnless(e.ownerId==id)(new ForbiddenException("仅创建教师可操作此试卷")))
  private[exams] def student(c:Connection,id:Long,exam:Long):IO[Exam]=for
    _ <- role(c,id,AccountRole.Student)
    e <- ExamTable.find(c,exam)
    assigned <- ExamTable.recipients(c,exam)
    _ <- IO.raiseUnless(e.status==ExamStatus.Published && e.publication.exists(p=>p.allStudents || assigned.contains(id)))(new ForbiddenException("试卷尚未发布、已撤回或未分配给你"))
  yield e
