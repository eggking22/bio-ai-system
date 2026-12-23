package services.questions.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport
object QuestionTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS questions (
    id INTEGER PRIMARY KEY, statement TEXT NOT NULL, answer BOOLEAN NOT NULL,
    explanation TEXT, difficulty VARCHAR(20) NOT NULL, cognitive_level VARCHAR(10) NOT NULL,
    source VARCHAR(30) NOT NULL, source_file TEXT, exam_name TEXT, exam_year INTEGER,
    textbook_chunk_ids TEXT NOT NULL, quality VARCHAR(20) NOT NULL,
    review_status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP)"""
  def initialize(c: Connection): IO[Unit] =
    JdbcSupport.statement(c,createSql)(p => { p.execute(); () })

