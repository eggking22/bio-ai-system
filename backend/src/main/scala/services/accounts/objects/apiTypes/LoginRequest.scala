package services.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

/** 学生与教师共用的登录输入；角色由数据库决定。
  * 密码仅用于服务端验证，不写入日志，不保存到数据库，不回传给客户端。
  */
final case class LoginRequest(
  /** 注册用户名。 */
  username: String,
  /** 用户输入的密码，通过安全传输提交给后端。 */
  password: String
):
  override def toString: String = "LoginRequest(<redacted>)"

object LoginRequest:
  given Encoder[LoginRequest] = deriveEncoder[LoginRequest]
  given Decoder[LoginRequest] = deriveDecoder[LoginRequest]
