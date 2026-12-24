package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.exams.objects.*
import services.exams.tables.ExamTable
import services.exams.utils.ExamAccess
/** 撤回后不再展示或接受提交，历史记录保留，不恢复为草稿。 */
final case class WithdrawExamMessage(teacher:Long,examId:Long) extends APIMessage[Exam]:
  def plan(c:Connection):IO[Exam]=for
    _ <- ExamTable.lock(c,examId)
    e <- ExamAccess.teacher(c,teacher,examId)
    _ <- IO(require(e.status==ExamStatus.Published,"仅已发布试卷可撤回"))
    updated=e.copy(status=ExamStatus.Withdrawn)
    _ <- ExamTable.update(c,updated)
  yield updated
