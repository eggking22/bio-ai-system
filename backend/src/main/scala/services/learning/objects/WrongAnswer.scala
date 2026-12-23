package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import java.time.Instant

/** 一次错误作答的摘要。 */
final case class WrongAnswer(
  /** 当时提交的答案 */
  selected: Boolean,
  /** 提交时间 */
  answeredAt: Instant
)

object WrongAnswer:
  given Encoder[WrongAnswer] = deriveEncoder[WrongAnswer]
  given Decoder[WrongAnswer] = deriveDecoder[WrongAnswer]
