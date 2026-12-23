package services.knowledge.routes
import cats.effect.IO
import java.sql.Connection
import io.circe.{Json, Decoder}
import io.circe.syntax.*
import services.knowledge.api.{GetGraphMessage,GetNodeQuestionsMessage}
object KnowledgeRoutes:
  /** 名称由消息类名统一推导，前端调用器使用相同规则。 */
  private def name(clazz: Class[?]): String = clazz.getSimpleName.stripSuffix("Message").toLowerCase(java.util.Locale.ROOT)
  val apiMessages: Map[String,(Json,Connection)=>IO[Json]] = Map(
    name(classOf[GetGraphMessage]) -> ((_,c) => GetGraphMessage().plan(c).map(_.asJson)),
    name(classOf[GetNodeQuestionsMessage]) -> ((json,c) =>
      IO.fromEither(json.hcursor.get[List[String]]("nodeIds").left.map(e=>new IllegalArgumentException(e.message)))
        .flatMap(ids=>GetNodeQuestionsMessage(ids).plan(c)).map(_.asJson))
  )
