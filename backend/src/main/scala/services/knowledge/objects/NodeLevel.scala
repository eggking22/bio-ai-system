package services.knowledge.objects

import io.circe.{Decoder, Encoder}

/** 知识节点层级。
  *
  * 领域是图谱展示根，不作为 NodeLevel 保存。
  * 前三层兼容原项目：章、节、小节/知识点。
  * 第四层和第五层提供常用名称；第六层以后使用
  * DeeperKnowledgePoint(depth)，因此继续细分不需要再次修改这个类型。
  */
enum NodeLevel:
  /** 章。 */
  case Chapter
  /** 节或节标题匹配。 */
  case Section
  /** 第三层知识点。 */
  case KnowledgePoint
  /** 第四层知识点。 */
  case SubKnowledgePoint
  /** 第五层知识点。 */
  case SubSubKnowledgePoint
  /** 第六层及更深的知识点。 */
  case DeeperKnowledgePoint(override val depth: Int)

  /** 从根节点开始计算的实际深度。 */
  def depth: Int = this match
    case NodeLevel.Chapter => 1
    case NodeLevel.Section => 2
    case NodeLevel.KnowledgePoint => 3
    case NodeLevel.SubKnowledgePoint => 4
    case NodeLevel.SubSubKnowledgePoint => 5
    case NodeLevel.DeeperKnowledgePoint(value) => value

object NodeLevel:
  /** 稳定的数据库和 API 字符串表示。 */
  def toString(value: NodeLevel): String = value match
    case NodeLevel.Chapter => "chapter"
    case NodeLevel.Section => "section"
    case NodeLevel.KnowledgePoint => "knowledge_point"
    case NodeLevel.SubKnowledgePoint => "sub_knowledge_point"
    case NodeLevel.SubSubKnowledgePoint => "sub_sub_knowledge_point"
    case NodeLevel.DeeperKnowledgePoint(depth) => s"knowledge_point_$depth"

  /** 解析固定别名和更深层级；层级必须是大于 5 的整数。 */
  def fromString(raw: String): Either[String, NodeLevel] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "chapter" => Right(NodeLevel.Chapter)
      case "section" => Right(NodeLevel.Section)
      case "knowledge_point" => Right(NodeLevel.KnowledgePoint)
      case "sub_knowledge_point" => Right(NodeLevel.SubKnowledgePoint)
      case "sub_sub_knowledge_point" => Right(NodeLevel.SubSubKnowledgePoint)
      case value if value.startsWith("knowledge_point_") =>
        value.stripPrefix("knowledge_point_").toIntOption match
          case Some(depth) if depth >= 6 => Right(NodeLevel.DeeperKnowledgePoint(depth))
          case _ => Left(s"知识点深度必须是大于 5 的整数：$raw")
      case other => Left(s"不支持的 NodeLevel 值： $other")

  given Encoder[NodeLevel] = Encoder.encodeString.contramap(toString)
  given Decoder[NodeLevel] = Decoder.decodeString.emap(fromString)
