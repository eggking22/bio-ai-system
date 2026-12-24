package services.review.api
import cats.effect.IO
import java.sql.Connection
import java.time.Instant
import services.system.api.{APIMessage,ForbiddenException}
import services.accounts.tables.AccountTable
import services.accounts.objects.AccountRole
import services.questions.objects.question.*
import services.questions.objects.classification.ReviewStatus
import services.questions.tables.QuestionTable
import services.review.objects.*
import services.review.tables.ReviewLogTable
/** 仅教师显式通过或拒绝；登录身份和审核署名来自后端账号。 */
final case class ReviewQuestionMessage(teacher:Long,questionId:QuestionId,action:ReviewAction,expectedContent:QuestionContent,reason:Option[String]) extends APIMessage[ReviewLog]:
  def plan(c:Connection):IO[ReviewLog]=for
    profiles <- AccountTable.profiles(c)
    reviewer <- IO.fromOption(profiles.find(p=>p.id==teacher && p.role==AccountRole.Teacher))(new ForbiddenException("仅教师可审核题目"))
    _ <- IO(require(action==ReviewAction.Approve || action==ReviewAction.Reject,"审核仅支持通过或拒绝"))
    _ <- IO(require(reason.forall(_.length<=2000),"审核备注不能超过 2000 字"))
    _ <- QuestionTable.lock(c,questionId)
    bank <- QuestionTable.list(c)
    before <- IO.fromOption(bank.find(_.id==questionId))(new IllegalArgumentException("题目不存在"))
    _ <- IO(require(before.content==expectedContent,"题目已变化，请重新检查后审核"))
    now=Instant.now
    after=before.copy(reviewStatus=if action==ReviewAction.Approve then ReviewStatus.Approved else ReviewStatus.Rejected,updatedAt=Some(now))
    log=ReviewLog(ReviewLogId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000000L,9000000000000000L)),questionId,ReviewerAttribution(Some(s"${reviewer.username} (#${reviewer.id})")),action,before,after,reason,now)
    _ <- QuestionTable.setReviewStatus(c,questionId,after.reviewStatus,now)
    _ <- ReviewLogTable.insert(c,log)
  yield log
