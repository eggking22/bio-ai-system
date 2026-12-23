package services.knowledge.objects.apiTypes
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
/** 图谱 API 的显式传输结构；字段与前端同名。 */
final case class GraphNode(id: String, name: String, domain: String, depth: Int, parentId: Option[String], sectionCode: String, importance: Int, tags: List[String])
object GraphNode:
  given Encoder[GraphNode] = deriveEncoder[GraphNode]
  given Decoder[GraphNode] = deriveDecoder[GraphNode]
