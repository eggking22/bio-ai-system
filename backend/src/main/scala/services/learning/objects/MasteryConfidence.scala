package services.learning.objects

import io.circe.{Decoder, Encoder}

/** 掌握度置信度 */
enum MasteryConfidence:
  /** 记录较少 */
  case Low
  /** 记录适中 */
  case Medium
  /** 记录充分 */
  case High

object MasteryConfidence:
  def toString(value: MasteryConfidence): String = value match
    case MasteryConfidence.Low => "low"
    case MasteryConfidence.Medium => "medium"
    case MasteryConfidence.High => "high"
  def fromString(raw: String): Either[String, MasteryConfidence] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "low" => Right(MasteryConfidence.Low)
      case "medium" => Right(MasteryConfidence.Medium)
      case "high" => Right(MasteryConfidence.High)
      case other => Left(s"不支持的掌握度置信度：$other")
  given Encoder[MasteryConfidence] = Encoder.encodeString.contramap(toString)
  given Decoder[MasteryConfidence] = Decoder.decodeString.emap(fromString)
