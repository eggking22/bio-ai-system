package services.knowledge.tables
import cats.effect.IO
import io.circe.Json
import io.circe.parser.parse
import java.sql.Connection

object NodeTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS nodes (
    id TEXT PRIMARY KEY, name TEXT NOT NULL, domain TEXT NOT NULL,
    depth INTEGER NOT NULL CHECK(depth>0), parent_id TEXT REFERENCES nodes(id),
    section_code TEXT NOT NULL, importance INTEGER NOT NULL, tags TEXT NOT NULL)"""
  private val insertSql = "INSERT INTO nodes SELECT ?,?,?,?,?,?,?,? WHERE NOT EXISTS (SELECT 1 FROM nodes WHERE id=?)"
  /** 幂等导入随应用迁入的节点，不覆盖用户后续修改。 */
  def initialize(c: Connection, nodes: List[Json] = Nil): IO[Unit] = IO.blocking {
    val s = c.createStatement()
    try s.execute(createSql) finally s.close()
    val p = c.prepareStatement(insertSql)
    try nodes.sortBy(_.hcursor.get[Int]("level").fold(throw _, identity)).foreach { json =>
      val h = json.hcursor
      def str(key: String) = h.get[String](key).fold(throw _, identity)
      p.setString(1,str("id")); p.setString(2,str("name")); p.setString(3,str("domain"))
      p.setInt(4,h.get[Int]("level").fold(throw _,identity))
      p.setString(5,h.get[Option[String]]("parent_id").fold(throw _,identity).orNull)
      p.setString(6,str("section_code")); p.setInt(7,h.get[Int]("importance").fold(throw _,identity))
      p.setString(8,h.get[List[String]]("tags").fold(throw _,identity).map(Json.fromString).pipeJson)
      p.setString(9,str("id"))
      p.executeUpdate()
    } finally p.close()
  }
  extension (values: List[Json])
    private def pipeJson: String = Json.fromValues(values).noSpaces
