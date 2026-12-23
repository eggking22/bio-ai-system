package services.accounts.objects.apiTypes
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.{deriveEncoder,deriveDecoder}
import services.accounts.objects.AccountRole
/** 登录后的公开资料；角色只能由数据库确定。 */
final case class LoginProfile(id: Long, username: String, role: AccountRole)
object LoginProfile:
  given Encoder[LoginProfile] = deriveEncoder
  given Decoder[LoginProfile] = deriveDecoder

