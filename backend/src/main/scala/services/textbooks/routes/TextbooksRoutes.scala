package services.textbooks.routes
import cats.effect.IO
import io.circe.Json
import io.circe.syntax.*
import java.nio.file.Path
import services.system.database.DatabaseSession
import services.textbooks.tables.TextbookTable
import services.textbooks.api.SearchTextbookMessage
import services.textbooks.objects.textbook.*
import services.textbooks.objects.search.*
import services.textbooks.objects.textbook.apiTypes.TextbookStructureResponse
/** 此服务先用短事务加载数据，再在事务外检索。 */
object TextbooksRoutes:
  val names=Set("listtextbooks","gettextbookstructure","searchtextbook")
  def handle(name: String,json: Json,bank: DatabaseSession,root: Path): IO[Json] =
    if name=="listtextbooks" then bank.transaction(TextbookTable.list).map(_.asJson)
    else
      val h=json.hcursor
      IO.fromEither(h.get[TextbookId]("textbookId").left.map(e=>new IllegalArgumentException(e.message))).flatMap { id =>
        if name=="gettextbookstructure" then bank.transaction(c=>TextbookTable.load(c,id)).map(d=>TextbookStructureResponse(id,d.nodes).asJson)
        else
          val request=for
            q <- h.get[String]("query")
            mode <- h.get[SearchMode]("mode")
            topK <- h.get[Int]("topK")
          yield (q,mode,topK)
          IO.fromEither(request.left.map(e=>new IllegalArgumentException(e.message))).flatMap { (q,mode,k) =>
            IO.raiseWhen(q.trim.isEmpty || q.length>1000 || k<1 || k>50)(new IllegalArgumentException("关键词需为 1–1000 字，返回条数为 1–50")) *>
            bank.read(c=>SearchTextbookMessage(q.trim,id,mode,k,root).plan(c)).map(_.asJson)
          }
      }
