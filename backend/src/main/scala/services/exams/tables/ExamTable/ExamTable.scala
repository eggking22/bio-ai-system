package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import services.exams.objects.Exam

/** Exam 持久化边界；业务写入尚未实现，禁止静默成功。 */
object ExamTable:
  def insert(c: Connection, value: Exam): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("exams 写入尚未实现"))

