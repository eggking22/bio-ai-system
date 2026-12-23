package services.textbooks.objects.search

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 检索参数；执行层校验数量为正数、rrfK 非负。 */
final case class RetrievalConfig(
  denseTopK: Int = 20,
  sparseTopK: Int = 20,
  rrfK: Int = 60,
  defaultTopK: Int = 5,
  minChunkChars: Int = 10
)

object RetrievalConfig:
  given Encoder[RetrievalConfig] = deriveEncoder[RetrievalConfig]
  given Decoder[RetrievalConfig] = deriveDecoder[RetrievalConfig]

