package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*

/** 一次单句判断作答；false 是有效答案。 */
final case class ExamAnswer(questionId:Long,selected:Boolean)
object ExamAnswer:
  given Encoder[ExamAnswer] = deriveEncoder
  given Decoder[ExamAnswer] = deriveDecoder
