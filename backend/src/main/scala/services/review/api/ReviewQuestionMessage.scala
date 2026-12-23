// 消息结构已定义；业务执行将在对象审核后实现。
// 仅处理审核通过/拒绝；Edit/Reclassify 应使用独立消息，ReviewAction 在此需收窄（审核点）。
package services.review.api

import services.questions.objects.question.QuestionId
import services.review.objects.ReviewAction
import services.review.objects.ReviewLog
import services.review.objects.ReviewerAttribution

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

final case class ReviewQuestionMessage(questionId: QuestionId, action: ReviewAction, reviewer: ReviewerAttribution, reason: Option[String]) extends APIMessage[ReviewLog]:
  override def plan(connection: Connection): IO[ReviewLog] =
    IO.raiseError(new UnsupportedOperationException("ReviewQuestionMessage 的业务逻辑尚未实现"))
