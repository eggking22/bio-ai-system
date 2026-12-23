package services.questions.objects.classification

import io.circe.{Encoder, Decoder}

/** 题目来源类别。 */
enum QuestionSource:
  /** 真题（兼容旧标签）。 */
  case RealExam
  /** AI 生成。 */
  case AiGenerated
  /** 人工录入。 */
  case Manual

object QuestionSource:
  def toString(value: QuestionSource): String = value match
    case QuestionSource.RealExam => "real_exam"
    case QuestionSource.AiGenerated => "ai_generated"
    case QuestionSource.Manual => "manual"
  def fromString(raw: String): Either[String, QuestionSource] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "real_exam" => Right(QuestionSource.RealExam)
    case "ai_generated" => Right(QuestionSource.AiGenerated)
    case "manual" => Right(QuestionSource.Manual)
    case other => Left(s"不支持的 QuestionSource 值： $other")
  given Encoder[QuestionSource] = Encoder.encodeString.contramap(toString)
  given Decoder[QuestionSource] = Decoder.decodeString.emap(fromString)
