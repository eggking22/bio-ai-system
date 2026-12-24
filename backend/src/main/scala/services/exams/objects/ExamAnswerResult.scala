package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*

/** 提交后反馈；判分来自保存时快照。 */
final case class ExamAnswerResult(questionId:Long,selected:Boolean,correct:Boolean,score:BigDecimal,answer:Boolean,explanation:Option[String])
object ExamAnswerResult:
  given Encoder[ExamAnswerResult] = deriveEncoder
  given Decoder[ExamAnswerResult] = deriveDecoder
