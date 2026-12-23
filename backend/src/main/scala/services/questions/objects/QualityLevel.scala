package services.questions.objects

import io.circe.{Encoder, Decoder}

/** 题目质量标签，保留旧系统的真题标签。 */
enum QualityLevel:
  /** 真题（兼容旧标签）。 */
  case RealExam
  /** 高。 */
  case High
  /** 中等。 */
  case Medium
  /** 低。 */
  case Low

object QualityLevel:
  def toString(value: QualityLevel): String = value match
    case QualityLevel.RealExam => "real_exam"
    case QualityLevel.High => "high"
    case QualityLevel.Medium => "medium"
    case QualityLevel.Low => "low"
  def fromString(raw: String): Either[String, QualityLevel] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "real_exam" => Right(QualityLevel.RealExam)
    case "high" => Right(QualityLevel.High)
    case "medium" => Right(QualityLevel.Medium)
    case "low" => Right(QualityLevel.Low)
    case other => Left(s"不支持的 QualityLevel 值： $other")
  given Encoder[QualityLevel] = Encoder.encodeString.contramap(toString)
  given Decoder[QualityLevel] = Decoder.decodeString.emap(fromString)
