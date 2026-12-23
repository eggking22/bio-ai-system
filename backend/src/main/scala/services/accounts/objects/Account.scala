package services.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import java.time.Instant

/** 账户公开资料，不包含密码哈希和登录令牌。 */
final case class Account(
  /** 账户 ID */
  id: AccountId,
  /** 唯一用户名 */
  username: String,
  /** 显示名称 */
  nickname: String,
  /** 学生或教师 */
  role: AccountRole,
  /** 注册时间 */
  createdAt: Instant,
  /** 最近登录时间 */
  lastLoginAt: Option[Instant]
)

object Account:
  given Encoder[Account] = deriveEncoder[Account]
  given Decoder[Account] = deriveDecoder[Account]
