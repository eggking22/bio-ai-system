package services.questions.objects.generation.objects.apiTypes
import services.questions.objects.generation.objects.GenerationSpec
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.{deriveEncoder,deriveDecoder}
/** 文本生成判断题请求；数量范围由 API 校验。 */
final case class GenerateQuestionsRequest(spec: GenerationSpec,count: Int,saveToBank: Boolean = false)
object GenerateQuestionsRequest:
  given Encoder[GenerateQuestionsRequest] = deriveEncoder[GenerateQuestionsRequest]
  given Decoder[GenerateQuestionsRequest] = deriveDecoder[GenerateQuestionsRequest]
