package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.learning.objects.AnswerRecord

/** AnswerRecord 持久化边界；业务写入尚未实现，禁止静默成功。 */
object AnswerRecordTable:
  def insert(c: Connection, value: AnswerRecord): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("answer_records 写入尚未实现"))

