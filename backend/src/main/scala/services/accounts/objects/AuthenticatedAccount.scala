package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 令牌验证后由后端创建；不得从前端请求直接反序列化为可信身份。 */
final case class AuthenticatedAccount(
  /** 已验证账户 */
  id: AccountId,
  /** 数据库确认的角色 */
  role: AccountRole
)

object AuthenticatedAccount:
  given Encoder[AuthenticatedAccount] = deriveEncoder[AuthenticatedAccount]
  given Decoder[AuthenticatedAccount] = deriveDecoder[AuthenticatedAccount]
