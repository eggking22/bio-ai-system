package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 片段与段落的有序多对多关联；与 chunk.paragraphIds 一致。 */
final case class ChunkParagraph(
  textbookId: TextbookId,
  chunkId: ChunkId,
  paragraphId: StructureNodeId,
  /** 段落在该片段中从零开始的顺序。 */
  position: Int
)

object ChunkParagraph:
  given Encoder[ChunkParagraph] = deriveEncoder[ChunkParagraph]
  given Decoder[ChunkParagraph] = deriveDecoder[ChunkParagraph]

