package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材标识。 */
final case class TextbookId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: String
)

object TextbookId:
  given Encoder[TextbookId] = deriveEncoder[TextbookId]
  given Decoder[TextbookId] = deriveDecoder[TextbookId]
