package services.questions.objects.classification
import services.questions.objects.question.QuestionId
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.{deriveEncoder,deriveDecoder}
/** 本次迁移草稿文字修正；仅旧文本完全一致且尚未审核时应用。 */
final case class LegacyStatementCorrection(questionId: QuestionId, before: String, after: String)
object LegacyStatementCorrection:
  given Encoder[LegacyStatementCorrection] = deriveEncoder
  given Decoder[LegacyStatementCorrection] = deriveDecoder

