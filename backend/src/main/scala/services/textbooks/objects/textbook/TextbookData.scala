package services.textbooks.objects.textbook
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
/** 数据库读取的教材快照；仅在短事务内加载，计算在事务外执行。 */
final case class TextbookData(book: Textbook, nodes: List[TextbookStructureNode], chunks: List[TextbookChunk])
object TextbookData:
  given Encoder[TextbookData] = deriveEncoder
  given Decoder[TextbookData] = deriveDecoder
