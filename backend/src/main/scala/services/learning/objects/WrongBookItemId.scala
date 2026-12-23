package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 独立业务标识，避免与其他 ID 混用。 */
final case class WrongBookItemId(
  /** 底层标识值 */
  value: Long
)

object WrongBookItemId:
  given Encoder[WrongBookItemId] = deriveEncoder[WrongBookItemId]
  given Decoder[WrongBookItemId] = deriveDecoder[WrongBookItemId]
