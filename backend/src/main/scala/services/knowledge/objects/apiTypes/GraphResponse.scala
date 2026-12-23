package services.knowledge.objects.apiTypes
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
/** 图谱 API 的显式传输结构；字段与前端同名。 */
final case class GraphResponse(nodes: List[GraphNode], links: List[GraphLink])
object GraphResponse:
  given Encoder[GraphResponse] = deriveEncoder[GraphResponse]
  given Decoder[GraphResponse] = deriveDecoder[GraphResponse]
