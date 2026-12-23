package services.questions.tables
import cats.effect.IO
import java.sql.Connection
import services.questions.objects.partition.QuestionPartition

/** QuestionPartition 持久化边界；业务写入尚未实现，禁止静默成功。 */
object QuestionPartitionTable:
  def insert(c: Connection, value: QuestionPartition): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("question_partitions 写入尚未实现"))

