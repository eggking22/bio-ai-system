package services.questions.objects.classification

import io.circe.{Encoder, Decoder}

/** 题目审核状态。 */
enum ReviewStatus:
  /** 待审核。 */
  case Pending
  /** 审核通过。 */
  case Approved
  /** 审核拒绝。 */
  case Rejected

object ReviewStatus:
  def toString(value: ReviewStatus): String = value match
    case ReviewStatus.Pending => "pending"
    case ReviewStatus.Approved => "approved"
    case ReviewStatus.Rejected => "rejected"
  def fromString(raw: String): Either[String, ReviewStatus] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "pending" => Right(ReviewStatus.Pending)
    case "approved" => Right(ReviewStatus.Approved)
    case "rejected" => Right(ReviewStatus.Rejected)
    case other => Left(s"不支持的 ReviewStatus 值： $other")
  given Encoder[ReviewStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[ReviewStatus] = Decoder.decodeString.emap(fromString)
