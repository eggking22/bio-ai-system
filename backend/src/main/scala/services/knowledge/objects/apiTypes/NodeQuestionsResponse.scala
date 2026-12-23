package services.knowledge.objects.apiTypes
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
/** 图谱 API 的显式传输结构；字段与前端同名。 */
final case class NodeQuestionsResponse(questions: List[GraphQuestion])
object NodeQuestionsResponse:
  given Encoder[NodeQuestionsResponse] = deriveEncoder[NodeQuestionsResponse]
  given Decoder[NodeQuestionsResponse] = deriveDecoder[NodeQuestionsResponse]
