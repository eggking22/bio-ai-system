package services.review.routes
import cats.effect.IO
import io.circe.Json
import io.circe.syntax.*
import services.system.database.DatabaseSession
import services.review.api.ReviewQuestionMessage
import services.review.objects.ReviewAction
import services.questions.objects.question.*
/** 从会话注入审核人身份，不信任前端自报身份。 */
object ReviewRoutes:
  def handle(json:Json,teacher:Long,bank:DatabaseSession):IO[Json]=
    val h=json.hcursor
    IO.fromEither((for
      id <- h.get[QuestionId]("questionId")
      action <- h.get[ReviewAction]("action")
      content <- h.get[QuestionContent]("expectedContent")
      reason <- h.get[Option[String]]("reason")
    yield ReviewQuestionMessage(teacher,id,action,content,reason)).left.map(e=>new IllegalArgumentException(e.message))).flatMap(m=>bank.transaction(m.plan)).map(log=>log.after.asJson)
