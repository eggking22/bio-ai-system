package services.system.api
import cats.effect.IO
import java.sql.Connection
import services.system.tables.HealthTable
/** 验证当前数据库连接可执行查询。 */
final case class HealthMessage() extends NoRequestMessage[Unit]:
  def plan(c: Connection): IO[Unit] = HealthTable.check(c)

