package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import java.time.Instant
/** 发布规则；全体包含发布后新注册的学生；截止时间为 UTC。 */
final case class ExamPublication(allStudents:Boolean,studentIds:List[Long],allowRepeat:Boolean,deadline:Option[Instant],publishedAt:Instant)
object ExamPublication:
  given Encoder[ExamPublication] = deriveEncoder
  given Decoder[ExamPublication] = deriveDecoder
