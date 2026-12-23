package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** diagnostic_sessions 的结构初始化；不执行业务写入。 */
object DiagnosticSessionTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS diagnostic_sessions (id VARCHAR(200) PRIMARY KEY, student_id INTEGER NOT NULL REFERENCES students(id), domain VARCHAR(200) NOT NULL, question_ids TEXT NOT NULL, status VARCHAR(30) NOT NULL, created_at TIMESTAMP NOT NULL, completed_at TIMESTAMP)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

