package services.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 教师注册输入；必须校验服务端发放的邀请凭据后创建教师账户。 */
final case class RegisterTeacherRequest(
  /** 用户名 */
  username: String,
  /** 提交密码；禁止日志记录 */
  password: String,
  /** 昵称 */
  nickname: String,
  /** 教师注册凭据，不能只凭前端选择角色 */
  invitationToken: String
)

object RegisterTeacherRequest:
  given Encoder[RegisterTeacherRequest] = deriveEncoder[RegisterTeacherRequest]
  given Decoder[RegisterTeacherRequest] = deriveDecoder[RegisterTeacherRequest]
