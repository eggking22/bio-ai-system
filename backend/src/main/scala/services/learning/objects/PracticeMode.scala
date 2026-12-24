package services.learning.objects

import io.circe.{Decoder, Encoder}

/** 练习模式 */
enum PracticeMode:
  /** 顺序练习 */
  case Exam
  case Sequential
  /** 诊断 */
  case Diagnostic
  /** 自适应练习 */
  case Adaptive
  /** 错题重练 */
  case WrongBook

object PracticeMode:
  def toString(value: PracticeMode): String = value match
    case PracticeMode.Exam => "exam"
    case PracticeMode.Sequential => "sequential"
    case PracticeMode.Diagnostic => "diagnostic"
    case PracticeMode.Adaptive => "adaptive"
    case PracticeMode.WrongBook => "wrongbook"
  def fromString(raw: String): Either[String, PracticeMode] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "exam" => Right(PracticeMode.Exam)
      case "sequential" => Right(PracticeMode.Sequential)
      case "diagnostic" => Right(PracticeMode.Diagnostic)
      case "adaptive" => Right(PracticeMode.Adaptive)
      case "wrongbook" => Right(PracticeMode.WrongBook)
      case other => Left(s"不支持的练习模式：$other")
  given Encoder[PracticeMode] = Encoder.encodeString.contramap(toString)
  given Decoder[PracticeMode] = Decoder.decodeString.emap(fromString)
