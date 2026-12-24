package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import services.knowledge.objects.NodeId
import services.questions.objects.classification.*
/** 组卷筛选；节点按直接挂载匹配，includeRealExams=false 时排除真题。 */
final case class ExamSpec(nodeIds:List[NodeId],difficulty:Option[Difficulty],totalQuestions:Int,reviewStatus:Option[ReviewStatus],source:Option[QuestionSource],includeRealExams:Boolean)
object ExamSpec:
  given Encoder[ExamSpec] = deriveEncoder
  given Decoder[ExamSpec] = deriveDecoder
