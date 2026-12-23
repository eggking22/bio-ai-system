package services.accounts.tables
import cats.effect.IO
import java.sql.Connection
import services.accounts.objects.Student

/** Student 持久化边界；业务写入尚未实现，禁止静默成功。 */
object StudentTable:
  def insert(c: Connection, value: Student): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("students 写入尚未实现"))

