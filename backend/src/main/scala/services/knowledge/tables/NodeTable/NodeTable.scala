package services.knowledge.tables
import cats.effect.IO
import io.circe.parser.decode
import java.sql.Connection
import services.knowledge.objects.apiTypes.GraphNode
object NodeTable:
  private val listSql = "SELECT * FROM nodes ORDER BY domain, depth, section_code, id"
  def list(c: Connection): IO[List[GraphNode]] = IO.blocking {
    val s = c.prepareStatement(listSql)
    try
      val r = s.executeQuery()
      val rows = List.newBuilder[GraphNode]
      while r.next() do
        rows += GraphNode(r.getString("id"),r.getString("name"),r.getString("domain"),
          r.getInt("depth"),Option(r.getString("parent_id")),r.getString("section_code"),
          r.getInt("importance"),decode[List[String]](r.getString("tags")).fold(throw _,identity))
      rows.result()
    finally s.close()
  }
