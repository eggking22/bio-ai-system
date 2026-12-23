package services.knowledge.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.knowledge.objects.apiTypes.NodeQuestionsResponse
import services.knowledge.tables.{NodeTable,QuestionNodeTable}
final case class GetNodeQuestionsMessage(nodeIds: List[String]) extends APIMessage[NodeQuestionsResponse]:
  def plan(c: Connection): IO[NodeQuestionsResponse] =
    for
      _ <- IO.raiseWhen(nodeIds.size > 10000)(new IllegalArgumentException("节点请求过多"))
      nodes <- NodeTable.list(c)
      _ <- IO.raiseWhen(!nodeIds.forall(id => nodes.exists(_.id==id)))(new IllegalArgumentException("节点不存在"))
      questions <- QuestionNodeTable.listForNodes(c,nodeIds.toSet)
    yield NodeQuestionsResponse(questions)
