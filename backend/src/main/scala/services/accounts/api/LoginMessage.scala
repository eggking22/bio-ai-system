package services.accounts.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.accounts.tables.AccountTable
import services.accounts.objects.apiTypes.LoginProfile
import services.accounts.utils.PasswordHash
/** 密码错误与用户不存在统一返回，禁止客户端自选角色。 */
final case class LoginMessage(username: String,password: String) extends APIMessage[LoginProfile]:
  override def toString: String = "LoginMessage(<redacted>)"
  def plan(c: Connection): IO[LoginProfile] =
    IO.raiseWhen(username.length>100 || password.length>1024)(new IllegalArgumentException("输入过长")) *>
    AccountTable.find(c,username).flatMap {
      case Some((profile,hash)) => IO.blocking(PasswordHash.verify(password,hash)).flatMap(ok=>
        if ok then IO.pure(profile) else IO.raiseError(new SecurityException("用户名或密码错误")))
      case None => IO.raiseError(new SecurityException("用户名或密码错误"))
    }

