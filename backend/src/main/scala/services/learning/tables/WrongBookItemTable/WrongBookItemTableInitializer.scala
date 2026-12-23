package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** wrongbook_items 的结构初始化；不执行业务写入。 */
object WrongBookItemTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS wrongbook_items (id INTEGER PRIMARY KEY, student_id INTEGER NOT NULL REFERENCES students(id), question_id INTEGER NOT NULL, node_id VARCHAR(200), error_count INTEGER NOT NULL, wrong_answers TEXT NOT NULL, last_wrong_at TIMESTAMP NOT NULL, reattempt_count INTEGER NOT NULL, resolved BOOLEAN NOT NULL, resolved_at TIMESTAMP, next_review_at TIMESTAMP, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, UNIQUE(student_id,question_id))"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

