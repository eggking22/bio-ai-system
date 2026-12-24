package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import java.time.Instant
/** 教师保存后的固定试卷，不随题库编辑变化。 */
final case class Exam(id:ExamId,name:String,description:Option[String],spec:Option[ExamSpec],createdAt:Instant,ownerId:Long,status:ExamStatus,publication:Option[ExamPublication])
object Exam:
  given Encoder[Exam] = deriveEncoder
  given Decoder[Exam] = deriveDecoder
