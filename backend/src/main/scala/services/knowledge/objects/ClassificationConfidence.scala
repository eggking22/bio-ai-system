package services.knowledge.objects

import io.circe.{Encoder, Decoder}

/** 题目与知识节点关联的置信等级。 */
enum ClassificationConfidence:
  /** 高。 */
  case High
  /** 中等。 */
  case Medium
  /** 低。 */
  case Low

object ClassificationConfidence:
  def toString(value: ClassificationConfidence): String = value match
    case ClassificationConfidence.High => "high"
    case ClassificationConfidence.Medium => "medium"
    case ClassificationConfidence.Low => "low"
  def fromString(raw: String): Either[String, ClassificationConfidence] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "high" => Right(ClassificationConfidence.High)
    case "medium" => Right(ClassificationConfidence.Medium)
    case "low" => Right(ClassificationConfidence.Low)
    case other => Left(s"不支持的 ClassificationConfidence 值： $other")
  given Encoder[ClassificationConfidence] = Encoder.encodeString.contramap(toString)
  given Decoder[ClassificationConfidence] = Decoder.decodeString.emap(fromString)
