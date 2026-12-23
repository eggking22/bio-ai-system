package services.textbooks.utils
import cats.effect.IO
import io.circe.Json
import io.circe.parser.parse
import java.nio.file.{Path,Files}
import scala.jdk.CollectionConverters.*
import services.textbooks.objects.textbook.*
/** 仅在首次导入时读取归档；所有解析均在事务外完成。 */
object TextbookAssets:
  private[textbooks] def load(root: Path): IO[List[TextbookData]] = IO.blocking {
    val directory=root.resolve("data/textbook/structure")
    val stream=Files.list(directory)
    val dirs=try stream.iterator.asScala.toList.sortBy(_.toString) finally stream.close()
    dirs.filter(Files.isDirectory(_)).map { dir =>
      val id=TextbookId(dir.getFileName.toString)
      def read(p: Path)=parse(Files.readString(p)).fold(throw _,identity)
      val document=read(dir.resolve("document.json"))
      def rawIds(j: Json): List[String] =
        j.hcursor.get[String]("node_id").fold(throw _,identity) :: j.hcursor.get[List[Json]]("children").getOrElse(Nil).flatMap(rawIds)
      val remaining=scala.collection.mutable.Map.from(rawIds(document).groupMapReduce(identity)(_=>1)(_+_))
      def walk(j: Json,parent: Option[StructureNodeId],position: Int): List[TextbookStructureNode] =
        val h=j.hcursor
        def str(k: String)=h.get[String](k).fold(throw _,identity)
        val original=str("node_id")
        val count=remaining(original)
        remaining(original)=count-1
        // 原结构重复 ID：保留每次出现；最后一次沿用原 ID，与原服务覆盖规则一致。
        val nid=StructureNodeId(if count==1 then original else s"$original~occurrence$count")
        val node=TextbookStructureNode(nid,id,parent,StructureNodeKind.fromString(str("node_type")).fold(e=>throw new IllegalArgumentException(e),identity),
          h.get[Int]("level").fold(throw _,identity),position,str("title"),str("text"),
          h.get[List[Int]]("pages").getOrElse(Nil),h.get[Option[String]]("heading_rule").getOrElse(None),h.get[Option[Double]]("heading_confidence").getOrElse(None))
        node :: h.get[List[Json]]("children").getOrElse(Nil).zipWithIndex.flatMap((child,i)=>walk(child,Some(nid),i))
      val nodes=walk(document,None,0)
      val lines=Files.readAllLines(root.resolve(s"data/textbook/chunks/${id.value}/chunks.jsonl")).asScala.filter(_.trim.nonEmpty)
      val chunks=lines.zipWithIndex.map { (line,i) =>
        val h=parse(line).fold(throw _,identity).hcursor
        TextbookChunk(ChunkId(h.get[String]("chunk_id").fold(throw _,identity)),id,
          h.get[String]("text").fold(throw _,identity),h.get[List[String]]("breadcrumb").fold(throw _,identity),
          h.get[List[Int]]("pages").fold(throw _,identity),h.get[List[String]]("paragraph_ids").fold(throw _,identity).map(StructureNodeId(_)),i)
      }.toList
      require(nodes.map(_.id).distinct.size==nodes.size,"教材节点 ID 重复")
      require(chunks.map(_.id).distinct.size==chunks.size,"教材片段 ID 重复")
      val paragraphs=nodes.filter(_.kind==StructureNodeKind.Paragraph).map(_.id).toSet
      require(chunks.forall(_.paragraphIds.forall(paragraphs.contains)),"片段回链段落不存在")
      TextbookData(Textbook(id,if id.value=="physiology" then "生理学" else id.value,id.value),nodes,chunks)
    }
  }
