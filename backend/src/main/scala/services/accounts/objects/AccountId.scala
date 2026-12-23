package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 独立业务标识，避免与其他 ID 混用。 */
final case class AccountId(
  /** 底层标识值 */
  value: Long
)

object AccountId:
  given Encoder[AccountId] = deriveEncoder[AccountId]
  given Decoder[AccountId] = deriveDecoder[AccountId]
