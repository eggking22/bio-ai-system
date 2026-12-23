package services.textbooks.utils
import cats.effect.IO
import io.circe.parser.decode
import services.textbooks.objects.textbook.ChunkNode
/** 在事务外读取随版本管理的静态关联，不在启动时重新推断分类。 */
object StaticChunkNodes:
  private[textbooks] def load:IO[List[ChunkNode]]=IO.blocking {
    val in=Option(getClass.getResourceAsStream("/textbook-chunk-nodes-v1.json")).getOrElse(throw new IllegalStateException("缺少静态教材节点关联"))
    val raw=try new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8) finally in.close()
    decode[List[ChunkNode]](raw).fold(throw _,identity)
  }
