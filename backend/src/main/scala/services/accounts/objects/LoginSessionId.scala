package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 独立业务标识，避免与其他 ID 混用。 */
final case class LoginSessionId(
  /** 底层标识值 */
  value: String
)

object LoginSessionId:
  given Encoder[LoginSessionId] = deriveEncoder[LoginSessionId]
  given Decoder[LoginSessionId] = deriveDecoder[LoginSessionId]
