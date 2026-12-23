package services.learning.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** node_masteries 的结构初始化；不执行业务写入。 */
object NodeMasteryTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS node_masteries (student_id INTEGER NOT NULL REFERENCES students(id), node_id VARCHAR(200) NOT NULL, attempts INTEGER NOT NULL, correct_count INTEGER NOT NULL, mastery REAL NOT NULL, recent_results TEXT NOT NULL, last_difficulty VARCHAR(20), status VARCHAR(30) NOT NULL, confidence VARCHAR(30) NOT NULL, first_at TIMESTAMP, last_at TIMESTAMP, PRIMARY KEY(student_id,node_id))"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

