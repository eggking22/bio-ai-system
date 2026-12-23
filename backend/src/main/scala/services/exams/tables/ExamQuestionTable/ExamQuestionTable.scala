package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import services.exams.objects.ExamQuestion

/** ExamQuestion 持久化边界；业务写入尚未实现，禁止静默成功。 */
object ExamQuestionTable:
  def insert(c: Connection, value: ExamQuestion): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("exam_questions 写入尚未实现"))

