package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.learning.objects.DiagnosticSession

/** DiagnosticSession 持久化边界；业务写入尚未实现，禁止静默成功。 */
object DiagnosticSessionTable:
  def insert(c: Connection, value: DiagnosticSession): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("diagnostic_sessions 写入尚未实现"))

