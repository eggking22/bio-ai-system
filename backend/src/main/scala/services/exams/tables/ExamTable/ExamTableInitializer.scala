package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** exams 的结构初始化；不执行业务写入。 */
object ExamTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS exams (id INTEGER PRIMARY KEY, name VARCHAR(200) NOT NULL, description TEXT, spec TEXT, created_at TIMESTAMP NOT NULL)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

