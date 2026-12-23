package services.system.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** 最小连接健康检查，SQL 留在 Table 边界。 */
object HealthTable:
  private val checkSql = "SELECT 1"
  def check(c: Connection): IO[Unit] =
    JdbcSupport.statement(c,checkSql) { p =>
      require(JdbcSupport.rows(p)(_.getInt(1)) == List(1),"数据库健康检查失败")
    }

