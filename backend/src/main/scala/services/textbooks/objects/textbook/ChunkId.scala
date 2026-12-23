package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材片段标识。 */
final case class ChunkId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: String
)

object ChunkId:
  given Encoder[ChunkId] = deriveEncoder[ChunkId]
  given Decoder[ChunkId] = deriveDecoder[ChunkId]
