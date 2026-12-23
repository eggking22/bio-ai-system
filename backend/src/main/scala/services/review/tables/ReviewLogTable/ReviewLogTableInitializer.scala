package services.review.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** review_logs 的结构初始化；不执行业务写入。 */
object ReviewLogTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS review_logs (id INTEGER PRIMARY KEY, question_id INTEGER NOT NULL REFERENCES questions(id), reviewer TEXT NOT NULL, action VARCHAR(30) NOT NULL, before_snapshot TEXT NOT NULL, after_snapshot TEXT NOT NULL, reason TEXT, created_at TIMESTAMP NOT NULL)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

