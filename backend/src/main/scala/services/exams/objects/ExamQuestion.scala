package services.exams.objects

import services.questions.objects.question.QuestionId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 试卷中的题目及排序。 */
final case class ExamQuestion(
  /** 所属试卷。 */
  examId: ExamId,
  /** 关联的题目。 */
  questionId: QuestionId,
  /** 题目在试卷中的顺序。 */
  order: Int,
  /** 可选题目分值。 */
  score: Option[BigDecimal]
)

object ExamQuestion:
  given Encoder[ExamQuestion] = deriveEncoder[ExamQuestion]
  given Decoder[ExamQuestion] = deriveDecoder[ExamQuestion]
