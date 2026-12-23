package services.review.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 审核日志标识。 */
final case class ReviewLogId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: Long
)

object ReviewLogId:
  given Encoder[ReviewLogId] = deriveEncoder[ReviewLogId]
  given Decoder[ReviewLogId] = deriveDecoder[ReviewLogId]
