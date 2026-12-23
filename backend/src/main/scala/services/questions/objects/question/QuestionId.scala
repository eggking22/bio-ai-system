   package services.questions.objects.question
import services.questions.objects.classification.*

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 题目标识。 */
final case class QuestionId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: Long
)

object QuestionId:
  given Encoder[QuestionId] = deriveEncoder[QuestionId]
  given Decoder[QuestionId] = deriveDecoder[QuestionId]
