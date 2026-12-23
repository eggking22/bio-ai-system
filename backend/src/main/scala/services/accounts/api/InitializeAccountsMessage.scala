package services.accounts.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.NoRequestMessage
import services.accounts.tables.*
import services.accounts.objects.AccountRole
import services.accounts.utils.PasswordHash
/** 仅首次插入开发账号，不覆盖已经存在的密码和角色。 */
final case class InitializeAccountsMessage() extends NoRequestMessage[Unit]:
  def plan(c: Connection): IO[Unit] =
    AccountTableInitializer.initialize(c) *> LoginSessionTableInitializer.initialize(c) *>
      IO.blocking(PasswordHash.hash("123456")).flatMap(h=>AccountTable.seed(c,1,"student1",AccountRole.Student,h)) *>
      IO.blocking(PasswordHash.hash("123456")).flatMap(h=>AccountTable.seed(c,2,"teacher1",AccountRole.Teacher,h))

