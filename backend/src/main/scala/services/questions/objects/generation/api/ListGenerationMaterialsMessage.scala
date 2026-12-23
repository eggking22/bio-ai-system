package services.questions.objects.generation.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.api.NoRequestMessage
import services.textbooks.tables.TextbookTable
import services.textbooks.objects.textbook.TextbookData
/** 为教师三个入口提供同一份数据库素材及关联，网络生成不在本操作中。 */
final case class ListGenerationMaterialsMessage() extends NoRequestMessage[List[TextbookData]]:
  def plan(c:Connection):IO[List[TextbookData]]=for
    books <- TextbookTable.list(c)
    data <- books.traverse(b=>TextbookTable.load(c,b.id))
  yield data
