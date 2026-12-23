package services.questions.tables
import cats.effect.IO
import java.sql.Connection
import services.questions.objects.partition.Partition

/** Partition 持久化边界；业务写入尚未实现，禁止静默成功。 */
object PartitionTable:
  def insert(c: Connection, value: Partition): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("partitions 写入尚未实现"))

