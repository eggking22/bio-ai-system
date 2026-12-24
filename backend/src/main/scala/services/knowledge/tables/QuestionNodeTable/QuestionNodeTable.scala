package services.knowledge.tables
import cats.effect.IO
import java.sql.Connection
import services.knowledge.objects.*
import services.knowledge.objects.apiTypes.GraphQuestion
import services.questions.objects.classification.{Difficulty,ReviewStatus}
import services.questions.tables.QuestionTable
import services.system.database.JdbcSupport

object QuestionNodeTable:
  private val insertSql = """INSERT INTO question_nodes(question_id,node_id,confidence)
    SELECT ?,?,? WHERE NOT EXISTS (SELECT 1 FROM question_nodes WHERE question_id=? AND node_id=?)"""
  def insert(c: Connection, relation: QuestionNode): IO[Unit] =
    JdbcSupport.statement(c,insertSql) { p =>
      p.setLong(1,relation.questionId.value); p.setString(2,relation.nodeId.value)
      p.setString(3,ClassificationConfidence.toString(relation.confidence))
      p.setLong(4,relation.questionId.value); p.setString(5,relation.nodeId.value)
      p.executeUpdate(); ()
    }
  private val listSql = "SELECT question_id,node_id FROM question_nodes ORDER BY question_id,node_id"
  def listForNodes(c: Connection,nodeIds: Set[String]): IO[List[GraphQuestion]] =
    for
      links <- JdbcSupport.statement(c,listSql)(p=>JdbcSupport.rows(p)(r=>(r.getLong(1),r.getString(2))))
      questions <- QuestionTable.list(c)
    yield questions.flatMap { q =>
      val ids = links.collect { case (id,node) if id==q.id.value => node }
      Option.when(ids.exists(nodeIds.contains))(GraphQuestion(q.id.value,q.content.body.statement,
        Difficulty.toString(q.content.difficulty),ReviewStatus.toString(q.reviewStatus),ids))
    }


  def assignments(c:Connection):IO[List[(Long,NodeId)]]=JdbcSupport.statement(c,listSql)(p=>JdbcSupport.rows(p)(r=>(r.getLong(1),NodeId(r.getString(2)))))
