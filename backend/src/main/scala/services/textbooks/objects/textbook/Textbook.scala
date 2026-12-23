package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材基本信息。 */
final case class Textbook(
  /** 当前记录的唯一标识。 */
  id: TextbookId,
  /** 教材标题。 */
  title: String,
  /** 可扩展的学科名称，例如生物化学。 */
  domain: String
)

object Textbook:
  given Encoder[Textbook] = deriveEncoder[Textbook]
  given Decoder[Textbook] = deriveDecoder[Textbook]
