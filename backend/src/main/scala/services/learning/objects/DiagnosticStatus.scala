package services.learning.objects

import io.circe.{Decoder, Encoder}

/** 诊断状态 */
enum DiagnosticStatus:
  /** 进行中 */
  case InProgress
  /** 已完成 */
  case Completed
  /** 已放弃 */
  case Abandoned

object DiagnosticStatus:
  def toString(value: DiagnosticStatus): String = value match
    case DiagnosticStatus.InProgress => "in_progress"
    case DiagnosticStatus.Completed => "completed"
    case DiagnosticStatus.Abandoned => "abandoned"
  def fromString(raw: String): Either[String, DiagnosticStatus] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "in_progress" => Right(DiagnosticStatus.InProgress)
      case "completed" => Right(DiagnosticStatus.Completed)
      case "abandoned" => Right(DiagnosticStatus.Abandoned)
      case other => Left(s"不支持的诊断状态：$other")
  given Encoder[DiagnosticStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[DiagnosticStatus] = Decoder.decodeString.emap(fromString)
