package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import java.time.Instant

/** 服务端登录会话。数据库凭据与登录会话属于同一 accounts 服务。 */
final case class LoginSession(
  /** 会话标识 */
  id: LoginSessionId,
  /** 所属账户 */
  accountId: AccountId,
  /** 令牌摘要；原始令牌仅在登录结果返回 */
  tokenHash: String,
  /** 过期时间 */
  expiresAt: Instant,
  /** 创建时间 */
  createdAt: Instant
)

object LoginSession:
  given Encoder[LoginSession] = deriveEncoder[LoginSession]
  given Decoder[LoginSession] = deriveDecoder[LoginSession]
