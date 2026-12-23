package services.textbooks.objects.search

import services.textbooks.objects.textbook.TextbookId
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 索引元数据；由迁移层转换原 manifest，不直接兼容原字段名。 */
final case class IndexManifest(
  textbookId: TextbookId,
  indexVersion: String,
  /** 原资产为 hash；未来可记录其他提供者，不能将其视为语义模型。 */
  embedder: String,
  embeddingModel: String,
  embeddingDimension: Int,
  configHash: String,
  chunkSetHash: String,
  numChunks: Int,
  /** 原资产时间未包含时区，保留本地日期时间语义。 */
  createdAt: java.time.LocalDateTime
)

object IndexManifest:
  given Encoder[IndexManifest] = deriveEncoder[IndexManifest]
  given Decoder[IndexManifest] = deriveDecoder[IndexManifest]

