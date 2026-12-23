package services.review.tables
import cats.effect.IO
import java.sql.Connection
import services.review.objects.ReviewLog

/** ReviewLog 持久化边界；业务写入尚未实现，禁止静默成功。 */
object ReviewLogTable:
  def insert(c: Connection, value: ReviewLog): IO[Unit] =
    IO.raiseError(new UnsupportedOperationException("review_logs 写入尚未实现"))

