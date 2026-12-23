package services.review.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 审核署名，不代表已验证的登录身份。 */
final case class ReviewerAttribution(
  /** 名称。 */
  name: Option[String]
)

object ReviewerAttribution:
  given Encoder[ReviewerAttribution] = deriveEncoder[ReviewerAttribution]
  given Decoder[ReviewerAttribution] = deriveDecoder[ReviewerAttribution]
