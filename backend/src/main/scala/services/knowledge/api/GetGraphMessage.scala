package services.knowledge.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.NoRequestMessage
import services.knowledge.objects.apiTypes.GraphResponse
import services.knowledge.tables.{NodeTable,NodeRelationTable}
final case class GetGraphMessage() extends NoRequestMessage[GraphResponse]:
  def plan(c: Connection): IO[GraphResponse] =
    for
      nodes <- NodeTable.list(c)
      links <- NodeRelationTable.list(c)
    yield GraphResponse(nodes,links)
