package services.exams.objects.apiTypes
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import services.questions.objects.question.Question
/** 去重后的实际抽题结果，不足时明确提示。 */
final case class ExamPreview(questions:List[Question],requested:Int,actual:Int,message:Option[String])
object ExamPreview:
  given Encoder[ExamPreview] = deriveEncoder
  given Decoder[ExamPreview] = deriveDecoder
