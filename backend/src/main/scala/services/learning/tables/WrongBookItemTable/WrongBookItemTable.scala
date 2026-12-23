package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.learning.objects.WrongBookItem

/** WrongBookItem 持久化边界；业务写入尚未实现，禁止静默成功。 */
object WrongBookItemTable:
  def insert(c: Connection, value: WrongBookItem): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("wrongbook_items 写入尚未实现"))

