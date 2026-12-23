package services.textbooks.objects.textbook

import services.knowledge.objects.NodeId
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材片段与知识节点的一条多对多关联。
  * textbookId 与 chunkId 共同定位片段；唯一性由后续关联表约束。
  * TextbookChunk.nodeIds 是这些关联在片段对象中的投影，不单独维护两份关系。
  */
final case class ChunkNode(
  textbookId: TextbookId,
  chunkId: ChunkId,
  nodeId: NodeId
)

object ChunkNode:
  given Encoder[ChunkNode] = deriveEncoder[ChunkNode]
  given Decoder[ChunkNode] = deriveDecoder[ChunkNode]
