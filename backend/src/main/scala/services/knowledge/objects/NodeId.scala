package services.knowledge.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 知识节点标识。 */
final case class NodeId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: String
)

object NodeId:
  given Encoder[NodeId] = deriveEncoder[NodeId]
  given Decoder[NodeId] = deriveDecoder[NodeId]
