package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材原始结构节点；parentId 支持任意深度，层级不限定为三级。 */
final case class TextbookStructureNode(
  id: StructureNodeId,
  textbookId: TextbookId,
  parentId: Option[StructureNodeId],
  kind: StructureNodeKind,
  /** 原资产层级值，不用于限制树深度。 */
  level: Int,
  /** 同一父节点下从零开始的顺序。 */
  siblingIndex: Int,
  title: String,
  text: String,
  pages: List[Int],
  /** 保留原识别规则和置信度，未识别时为空。 */
  headingRule: Option[String],
  headingConfidence: Option[Double]
)

object TextbookStructureNode:
  given Encoder[TextbookStructureNode] = deriveEncoder[TextbookStructureNode]
  given Decoder[TextbookStructureNode] = deriveDecoder[TextbookStructureNode]

