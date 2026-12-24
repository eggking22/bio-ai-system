package services.exams.objects
import io.circe.{Encoder,Decoder}
/** 草稿不可见；已撤回为终态，不删除历史答卷。 */
enum ExamStatus:
  case Draft,Published,Withdrawn
object ExamStatus:
  given Encoder[ExamStatus]=Encoder.encodeString.contramap(_.toString.toLowerCase)
  given Decoder[ExamStatus]=Decoder.decodeString.emap(s=>ExamStatus.values.find(_.toString.equalsIgnoreCase(s)).toRight("无效试卷状态"))
