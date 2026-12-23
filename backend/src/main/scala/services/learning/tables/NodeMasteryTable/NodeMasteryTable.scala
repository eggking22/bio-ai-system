package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.learning.objects.NodeMastery

/** NodeMastery 持久化边界；业务写入尚未实现，禁止静默成功。 */
object NodeMasteryTable:
  def insert(c: Connection, value: NodeMastery): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("node_masteries 写入尚未实现"))

