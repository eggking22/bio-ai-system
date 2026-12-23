package services.knowledge.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 知识图谱中的任意层级节点。
  *
  * parentId 让层级关系不依赖 sectionCode 的字符串解析；
  * sectionCode 仍可保留作为教材章节展示编码。
  */
final case class Node(
  /** 当前记录的唯一标识。 */
  id: NodeId,
  /** 名称。 */
  name: String,
  /** 所属级别。 */
  level: NodeLevel,
  /** 直接父节点；顶层章节点没有父节点。 */
  parentId: Option[NodeId],
  /** 章节路径编码，例如 2.1。 */
  sectionCode: String,
  /** 重要性，业务校验范围为 1 到 5。 */
  importance: Int,
  /** 用于搜索和分类的标签。 */
  tags: List[String]
)

object Node:
  given Encoder[Node] = deriveEncoder[Node]
  given Decoder[Node] = deriveDecoder[Node]
