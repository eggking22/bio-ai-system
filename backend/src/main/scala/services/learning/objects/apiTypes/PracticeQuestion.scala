package services.learning.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.questions.objects.question.QuestionId
import services.questions.objects.classification.Difficulty
import services.knowledge.objects.NodeId

/** 学生作答前的题目投影，结构中不包含答案和解析。 */
final case class PracticeQuestion(
  /** 题目 */
  id: QuestionId,
  /** 唯一待判断陈述 */
  statement: String,
  /** 难度 */
  difficulty: Difficulty,
  /** 知识关联 */
  nodeIds: List[NodeId]
)

object PracticeQuestion:
  given Encoder[PracticeQuestion] = deriveEncoder[PracticeQuestion]
  given Decoder[PracticeQuestion] = deriveDecoder[PracticeQuestion]
