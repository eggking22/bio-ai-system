package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.accounts.objects.AccountId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId
import java.time.Instant

/** 诊断会话；有序题单与学习记录共同确定进度。 */
final case class DiagnosticSession(
  /** 练习会话标识 */
  id: PracticeSessionId,
  /** 会话所有者 */
  studentId: AccountId,
  /** 诊断学科 */
  domain: String,
  /** 固定的有序题单；题量由列表长度得到 */
  questionIds: List[QuestionId],
  /** 会话状态 */
  status: DiagnosticStatus,
  /** 开始时间 */
  createdAt: Instant,
  /** 完成时间，仅 Completed 时有值 */
  completedAt: Option[Instant]
)

object DiagnosticSession:
  given Encoder[DiagnosticSession] = deriveEncoder[DiagnosticSession]
  given Decoder[DiagnosticSession] = deriveDecoder[DiagnosticSession]
