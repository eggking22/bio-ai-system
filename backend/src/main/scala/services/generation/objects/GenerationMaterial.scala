package services.generation.objects

import services.knowledge.objects.NodeId
import services.textbooks.objects.textbook.ChunkId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 命题素材及来源证据。 */
final case class GenerationMaterial(
  /** 正文文本。 */
  text: String,
  /** 关联或选中的知识节点。 */
  nodeIds: List[NodeId],
  /** 采用的模式。 */
  mode: MaterialMode,
  /** 教材片段 ID；无教材依据时为空列表。 */
  chunkIds: List[ChunkId]
)

object GenerationMaterial:
  given Encoder[GenerationMaterial] = deriveEncoder[GenerationMaterial]
  given Decoder[GenerationMaterial] = deriveDecoder[GenerationMaterial]
