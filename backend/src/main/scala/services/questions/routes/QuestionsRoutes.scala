package services.questions.routes
import cats.effect.IO
import java.sql.Connection
import io.circe.Json
import io.circe.syntax.*
import services.questions.api.ListQuestionsMessage
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.objects.partition.*

object QuestionsRoutes:
  val apiMessages: Map[String,(Json,Connection)=>IO[Json]] = Map(
    classOf[ListQuestionsMessage].getSimpleName.stripSuffix("Message").toLowerCase(java.util.Locale.ROOT) ->
      ((json,c) =>
        val h = json.hcursor
        val request = for
          difficulty <- h.get[Option[Difficulty]]("difficulty")
          status <- h.get[Option[ReviewStatus]]("status")
          source <- h.get[Option[QuestionSource]]("source")
          search <- h.get[String]("search")
        yield ListQuestionsMessage(difficulty,status,source,search)
        IO.fromEither(request.left.map(e=>new IllegalArgumentException(e.message)))
          .flatMap(_.plan(c)).map(q=>Json.obj("questions"->q.asJson)))
  )

