package services.knowledge.tables
import cats.effect.IO
import java.sql.Connection
import services.knowledge.objects.apiTypes.GraphLink
object NodeRelationTable:
  private val listSql = "SELECT source,target,relation_type FROM node_relations"
  def list(c: Connection): IO[List[GraphLink]] = IO.blocking {
    val s=c.prepareStatement(listSql)
    try
      val r=s.executeQuery(); val rows=List.newBuilder[GraphLink]
      while r.next() do rows += GraphLink(r.getString(1),r.getString(2),r.getString(3))
      rows.result()
    finally s.close()
  }
