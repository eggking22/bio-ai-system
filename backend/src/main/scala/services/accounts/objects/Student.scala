package services.accounts.objects
import java.time.Instant
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 学习库的学生资料；id 与账户 ID 相同，跨库账户有效性由账户服务校验。 */
final case class Student(
  id: AccountId,
  nickname: String,
  createdAt: Instant
)
object Student:
  given Encoder[Student] = deriveEncoder[Student]
  given Decoder[Student] = deriveDecoder[Student]

