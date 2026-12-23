package services.questions.objects.generation.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.questions.objects.generation.objects.*
/** 教材模式只接受数据库内的片段，忽略客户端正文；不在事务内调用模型。 */
final case class ResolveGenerationMaterialMessage(material:GenerationMaterial) extends APIMessage[GenerationMaterial]:
  def plan(c:Connection):IO[GenerationMaterial]=
    if material.mode==MaterialMode.PastedText then IO.pure(material.copy(nodeIds=Nil,chunkIds=Nil,textbookId=None))
    else for
      data <- ListGenerationMaterialsMessage().plan(c)
      book <- IO.fromOption(data.find(d=>material.textbookId.contains(d.book.id)))(new IllegalArgumentException("请选择教材"))
      chunks <- IO {
        require(material.chunkIds.nonEmpty && material.chunkIds.size<=100,"请选择 1–100 个教材片段")
        val selected=material.chunkIds.distinct.map(id=>book.chunks.find(_.id==id).getOrElse(throw new IllegalArgumentException("教材片段不存在")))
        if material.mode==MaterialMode.Graph then
          require(material.nodeIds.nonEmpty,"请选择知识节点")
          require(selected.forall(ch=>ch.nodeIds.exists(material.nodeIds.contains)),"片段未关联所选节点，请刷新素材")
        val text=selected.map(_.text).mkString("\n\n")
        require(text.nonEmpty && text.length<=30000,"所选素材超过 30000 字，请减少片段")
        material.copy(text=text,chunkIds=selected.map(_.id),nodeIds=Nil)
      }
    yield chunks
