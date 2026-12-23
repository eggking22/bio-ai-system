package services.questions.objects.generation.objects.apiTypes
import services.questions.objects.generation.objects.GeneratedQuestion
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.{deriveEncoder,deriveDecoder}
/** 批量生成结果；题目尚未自动写入题库。 */
final case class GenerateQuestionsResponse(questions: List[GeneratedQuestion],savedQuestionIds: List[Long] = Nil)
object GenerateQuestionsResponse:
  given Encoder[GenerateQuestionsResponse] = deriveEncoder[GenerateQuestionsResponse]
  given Decoder[GenerateQuestionsResponse] = deriveDecoder[GenerateQuestionsResponse]
