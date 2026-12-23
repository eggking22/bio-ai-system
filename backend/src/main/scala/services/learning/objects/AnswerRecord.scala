package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.accounts.objects.AccountId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId
import java.time.Instant

/** 一次真实作答记录。studentId 引用 accounts 中的学生角色账户。 */
final case class AnswerRecord(
  /** 记录 ID */
  id: AnswerRecordId,
  /** 学生账户 */
  studentId: AccountId,
  /** 题目 */
  questionId: QuestionId,
  /** 练习入口节点 */
  nodeId: Option[NodeId],
  /** 学生判断；false 是有效答案，不表示未答 */
  selected: Boolean,
  /** 后端计算的判分结果 */
  isCorrect: Boolean,
  /** 耗时秒数，须非负 */
  timeCostSec: Option[Int],
  /** 练习模式 */
  mode: PracticeMode,
  /** 练习会话，与登录会话不同 */
  sessionId: Option[PracticeSessionId],
  /** 提交时间 */
  createdAt: Instant
)

object AnswerRecord:
  given Encoder[AnswerRecord] = deriveEncoder[AnswerRecord]
  given Decoder[AnswerRecord] = deriveDecoder[AnswerRecord]
