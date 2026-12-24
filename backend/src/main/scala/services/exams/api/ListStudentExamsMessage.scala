package services.exams.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.api.APIMessage
import services.accounts.objects.AccountRole
import services.exams.objects.ExamStatus
import services.exams.objects.apiTypes.StudentExamView
import services.exams.tables.ExamTable
import services.exams.utils.ExamAccess
/** 草稿、撤回和未分配试卷在学生列表中不可见。 */
final case class ListStudentExamsMessage(student:Long) extends APIMessage[List[StudentExamView]]:
  def plan(c:Connection):IO[List[StudentExamView]]=for
    _ <- ExamAccess.role(c,student,AccountRole.Student)
    all <- ExamTable.list(c)
    visible <- all.filter(_.status==ExamStatus.Published).filterA(e=>ExamTable.recipients(c,e.id.value).map(ids=>e.publication.exists(_.allStudents)||ids.contains(student)))
    result <- visible.traverse(e=>GetStudentExamMessage(student,e.id.value).plan(c))
  yield result
