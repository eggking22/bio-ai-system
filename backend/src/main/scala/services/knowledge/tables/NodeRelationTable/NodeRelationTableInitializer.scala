package services.knowledge.tables
import cats.effect.IO
import java.sql.Connection
import io.circe.parser.parse
object NodeRelationTableInitializer:
  private val createSql = "CREATE TABLE IF NOT EXISTS node_relations (source TEXT NOT NULL REFERENCES nodes(id), target TEXT NOT NULL REFERENCES nodes(id), relation_type TEXT NOT NULL, PRIMARY KEY(source,target,relation_type))"
  private val insertSql = "INSERT INTO node_relations SELECT ?,?,? WHERE NOT EXISTS (SELECT 1 FROM node_relations WHERE source=? AND target=? AND relation_type=?)"
  def initialize(c: Connection, links: List[services.knowledge.objects.apiTypes.GraphLink] = Nil): IO[Unit] = IO.blocking {
    val s=c.createStatement(); try s.execute(createSql) finally s.close()
    val p=c.prepareStatement(insertSql)
    try links.foreach { l =>
      p.setString(1,l.source); p.setString(2,l.target); p.setString(3,l.relationType); p.setString(4,l.source); p.setString(5,l.target); p.setString(6,l.relationType); p.executeUpdate()
    } finally p.close()
  }
