package services.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.accounts.objects.Account
import java.time.Instant

/** 登录返回资料；前端根据账户角色进入相应页面。 */
final case class LoginResponse(
  /** 公开账户资料 */
  account: Account,
  /** 登录令牌 */
  token: String,
  /** 过期时间 */
  expiresAt: Instant
)

object LoginResponse:
  given Encoder[LoginResponse] = deriveEncoder[LoginResponse]
  given Decoder[LoginResponse] = deriveDecoder[LoginResponse]
