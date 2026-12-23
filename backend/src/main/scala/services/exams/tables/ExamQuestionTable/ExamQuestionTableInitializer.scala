package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport

/** exam_questions 的结构初始化；不执行业务写入。 */
object ExamQuestionTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS exam_questions (exam_id INTEGER NOT NULL REFERENCES exams(id), question_id INTEGER NOT NULL REFERENCES questions(id), order_number INTEGER NOT NULL, score DECIMAL(10,2), PRIMARY KEY(exam_id,question_id), UNIQUE(exam_id,order_number))"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c, createSql)(p => { p.execute(); () })

