package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import services.questions.objects.question.*
import services.knowledge.objects.NodeId
/** 保存题目 ID、顺序、分值及内容和知识节点快照。 */
final case class ExamQuestion(examId:ExamId,questionId:QuestionId,order:Int,score:BigDecimal,snapshot:QuestionContent,nodeIds:List[NodeId])
object ExamQuestion:
  given Encoder[ExamQuestion] = deriveEncoder
  given Decoder[ExamQuestion] = deriveDecoder
