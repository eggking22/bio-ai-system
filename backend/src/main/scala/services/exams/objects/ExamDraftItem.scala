package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import services.questions.objects.question.*
/** 预览保存参数；校验预览内容与题库仍一致，避免静默换题。 */
final case class ExamDraftItem(questionId:QuestionId,score:BigDecimal,expectedContent:QuestionContent)
object ExamDraftItem:
  given Encoder[ExamDraftItem] = deriveEncoder
  given Decoder[ExamDraftItem] = deriveDecoder
