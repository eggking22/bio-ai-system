package services.knowledge.objects.apiTypes
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
/** 图谱 API 的显式传输结构；字段与前端同名。 */
final case class GraphQuestion(id: Long, statement: String, difficulty: String, reviewStatus: String, nodeIds: List[String])
object GraphQuestion:
  given Encoder[GraphQuestion] = deriveEncoder[GraphQuestion]
  given Decoder[GraphQuestion] = deriveDecoder[GraphQuestion]
