package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.questions.objects.classification.Difficulty

/** 掌握度算法所需的历史结果，列表按最近在前排序。 */
final case class RecentAnswerResult(
  /** 是否正确 */
  correct: Boolean,
  /** 作答时题目难度 */
  difficulty: Difficulty
)

object RecentAnswerResult:
  given Encoder[RecentAnswerResult] = deriveEncoder[RecentAnswerResult]
  given Decoder[RecentAnswerResult] = deriveDecoder[RecentAnswerResult]
