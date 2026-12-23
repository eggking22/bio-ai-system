package services.textbooks.api
import cats.effect.IO
import java.sql.Connection
import java.nio.file.Path
import services.system.api.APIMessage
import services.textbooks.tables.TextbookTable
import services.textbooks.objects.textbook.*
import services.textbooks.objects.search.*
import services.textbooks.objects.search.apiTypes.SearchTextbookResponse
import services.textbooks.utils.TextbookRetrieval
/** 查询连接为自动提交模式；检索不在数据库事务内。 */
final case class SearchTextbookMessage(query: String,textbookId: TextbookId,mode: SearchMode,topK: Int,root: Path) extends APIMessage[SearchTextbookResponse]:
  override def plan(c: Connection): IO[SearchTextbookResponse] =
    for
      start <- IO.monotonic
      data <- TextbookTable.load(c,textbookId)
      hits <- TextbookRetrieval.search(root,data,query,mode,topK)
      end <- IO.monotonic
    yield SearchTextbookResponse(query,textbookId,mode,data.chunks.size,(end-start).toMillis,hits)
