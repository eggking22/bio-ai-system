package services.knowledge.tables
import cats.effect.IO
import java.sql.Connection
object QuestionNodeTableInitializer:
  private val createSql = "CREATE TABLE IF NOT EXISTS question_nodes (question_id INTEGER NOT NULL REFERENCES questions(id), node_id TEXT NOT NULL REFERENCES nodes(id), confidence TEXT NOT NULL, PRIMARY KEY(question_id,node_id))"
  def initialize(c: Connection): IO[Unit] = IO.blocking {
    val s=c.createStatement(); try { s.execute(createSql); () } finally s.close()
  }
