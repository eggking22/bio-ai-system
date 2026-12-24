package services.exams.objects.apiTypes
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import services.exams.objects.*
/** 仅教师可读取的快照详情。 */
final case class ExamDetail(exam:Exam,questions:List[ExamQuestion])
object ExamDetail:
  given Encoder[ExamDetail] = deriveEncoder
  given Decoder[ExamDetail] = deriveDecoder
