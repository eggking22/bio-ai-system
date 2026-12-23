package services.knowledge.objects

import io.circe.{Encoder, Decoder}

/** 知识图谱关系类别。 */
enum RelationType:
  /** 父节点指向子节点。 */
  case BelongsTo
  /** 相关知识。 */
  case Related
  /** 先修知识指向后继知识。 */
  case Prerequisite

object RelationType:
  def toString(value: RelationType): String = value match
    case RelationType.BelongsTo => "belongs_to"
    case RelationType.Related => "related"
    case RelationType.Prerequisite => "prerequisite"
  def fromString(raw: String): Either[String, RelationType] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "belongs_to" => Right(RelationType.BelongsTo)
    case "related" => Right(RelationType.Related)
    case "prerequisite" => Right(RelationType.Prerequisite)
    case other => Left(s"不支持的 RelationType 值： $other")
  given Encoder[RelationType] = Encoder.encodeString.contramap(toString)
  given Decoder[RelationType] = Decoder.decodeString.emap(fromString)
