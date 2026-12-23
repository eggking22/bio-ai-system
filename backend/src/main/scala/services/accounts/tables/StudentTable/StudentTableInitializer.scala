package services.accounts.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** students 的结构初始化；不执行业务写入。 */
object StudentTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS students (id INTEGER PRIMARY KEY, nickname VARCHAR(200) NOT NULL, created_at TIMESTAMP NOT NULL)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

