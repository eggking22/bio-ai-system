package services.textbooks.utils
import cats.effect.{IO,Resource}
import io.circe.Json
import io.circe.syntax.*
import io.circe.parser.decode
import java.nio.file.Path
import scala.concurrent.duration.*
import services.textbooks.objects.textbook.*
import services.textbooks.objects.search.*
/** 原 NumPy/jieba 算法兼容边界；进程在事务外运行，超时或取消后关闭。 */
object TextbookRetrieval:
  private[textbooks] def search(root: Path,data: TextbookData,query: String,mode: SearchMode,topK: Int): IO[List[SearchHit]] =
    val python=sys.env.getOrElse("BIO_TEXTBOOK_PYTHON",root.resolve(".venv-textbook/Scripts/python.exe").toString)
    val worker=root.resolve("backend/src/main/scala/services/textbooks/utils/retrieval_worker.py")
    val index=root.resolve("data/textbook/index").resolve(data.book.id.value)
    Resource.make(IO.blocking(new ProcessBuilder(python,"-X","utf8",worker.toString,index.toString).redirectError(ProcessBuilder.Redirect.INHERIT).start()))(p=>IO.blocking {p.destroyForcibly(); ()}).use { p =>
      val payload=Json.obj("query"->query.asJson,"mode"->mode.asJson,"topK"->topK.asJson,"chunks"->data.chunks.asJson)
      IO.blocking {val out=p.getOutputStream;try out.write(payload.noSpaces.getBytes("UTF-8")) finally out.close()} *>
      IO.interruptible {
        val in=p.getInputStream
        val raw=try new String(in.readAllBytes(),"UTF-8") finally in.close()
        require(p.waitFor()==0,"教材检索计算失败，请检查 Python 依赖和索引")
        decode[List[SearchHit]](raw).fold(throw _,identity)
      }.timeout(60.seconds)
    }
