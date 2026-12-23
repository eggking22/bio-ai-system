package services.questions.objects.generation.api
import cats.effect.IO
import java.nio.file.Path
import services.questions.objects.generation.objects.apiTypes.*
/** 纯生成流程不借用数据库连接，不自动入库。 */
final case class GenerateQuestionMessage(request: GenerateQuestionsRequest,root: Path,nodes:List[services.knowledge.objects.apiTypes.GraphNode]):
  def plan: IO[GenerateQuestionsResponse] =
    IO.raiseWhen(request.saveToBank)(new IllegalArgumentException("请先预览，再使用保存接口入库")) *>
      services.questions.objects.generation.utils.QuestionGenerator.generate(request,root,nodes).map(result=>result.copy(questions=result.questions.map(q=>q.copy(textbookChunkIds=request.spec.material.chunkIds))))
