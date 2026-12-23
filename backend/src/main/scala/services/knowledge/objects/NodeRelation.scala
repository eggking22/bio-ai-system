package services.knowledge.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 知识节点之间的有向关系。 */
final case class NodeRelation(
  /** 来源类别或关系起点。 */
  source: NodeId,
  /** 关系终点。 */
  target: NodeId,
  /** 所属、相关或先修关系。 */
  relationType: RelationType
)

object NodeRelation:
  given Encoder[NodeRelation] = deriveEncoder[NodeRelation]
  given Decoder[NodeRelation] = deriveDecoder[NodeRelation]
