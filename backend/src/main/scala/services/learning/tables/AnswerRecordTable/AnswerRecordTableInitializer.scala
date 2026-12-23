package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** answer_records 的结构初始化；不执行业务写入。 */
object AnswerRecordTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS answer_records (id INTEGER PRIMARY KEY, student_id INTEGER NOT NULL REFERENCES students(id), question_id INTEGER NOT NULL, node_id VARCHAR(200), selected BOOLEAN NOT NULL, is_correct BOOLEAN NOT NULL, time_cost_sec INTEGER, mode VARCHAR(30) NOT NULL, session_id VARCHAR(200), created_at TIMESTAMP NOT NULL)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

