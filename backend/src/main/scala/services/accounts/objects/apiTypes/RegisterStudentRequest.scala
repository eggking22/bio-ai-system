package services.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 学生自主注册输入；客户端不能指定教师角色。 */
final case class RegisterStudentRequest(
  /** 用户名 */
  username: String,
  /** 提交密码；禁止日志记录 */
  password: String,
  /** 昵称 */
  nickname: String
)

object RegisterStudentRequest:
  given Encoder[RegisterStudentRequest] = deriveEncoder[RegisterStudentRequest]
  given Decoder[RegisterStudentRequest] = deriveDecoder[RegisterStudentRequest]
