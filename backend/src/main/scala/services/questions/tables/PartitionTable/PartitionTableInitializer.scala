package services.questions.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** partitions 的结构初始化；不执行业务写入。 */
object PartitionTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS partitions (id INTEGER PRIMARY KEY, name VARCHAR(200) NOT NULL UNIQUE, description TEXT, sort_order INTEGER NOT NULL)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

