package services.exams.objects.apiTypes
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import java.time.Instant
/** 仅返回已发布且有权限的试卷。 */
final case class StudentExamView(id:Long,name:String,description:Option[String],deadline:Option[Instant],allowRepeat:Boolean,attempts:Int,canSubmit:Boolean,questions:List[StudentExamQuestion])
object StudentExamView:
  given Encoder[StudentExamView] = deriveEncoder
  given Decoder[StudentExamView] = deriveDecoder
