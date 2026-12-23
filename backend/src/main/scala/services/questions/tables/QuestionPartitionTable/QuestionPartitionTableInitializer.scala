package services.questions.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** question_partitions 的结构初始化；不执行业务写入。 */
object QuestionPartitionTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS question_partitions (question_id INTEGER NOT NULL REFERENCES questions(id), partition_id INTEGER NOT NULL REFERENCES partitions(id), PRIMARY KEY(question_id,partition_id))"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

