package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 仅用于持久化的凭据类型，不注册为任何 API 响应。 */
final case class AccountCredential(
  /** 所属账户 */
  accountId: AccountId,
  /** 带随机盐的密码哈希编码串，需包含算法和工作参数；禁止明文、可逆加密及返回前端。
    * 注册 API 需通过可信的密码哈希实现生成此值；本数据结构本身不执行哈希。
    */
  passwordHash: String
)

object AccountCredential:
  given Encoder[AccountCredential] = deriveEncoder[AccountCredential]
  given Decoder[AccountCredential] = deriveDecoder[AccountCredential]
