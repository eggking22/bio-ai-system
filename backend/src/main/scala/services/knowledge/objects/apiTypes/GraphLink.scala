package services.knowledge.objects.apiTypes
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
/** 图谱 API 的显式传输结构；字段与前端同名。 */
final case class GraphLink(source: String, target: String, relationType: String)
object GraphLink:
  given Encoder[GraphLink] = deriveEncoder[GraphLink]
  given Decoder[GraphLink] = deriveDecoder[GraphLink]
