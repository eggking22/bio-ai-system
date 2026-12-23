package services.accounts.routes
import cats.effect.IO
import java.security.{SecureRandom,MessageDigest}
import java.util.{Base64,HexFormat}
import java.time.Instant
import io.circe.Json
import io.circe.syntax.*
import com.sun.net.httpserver.HttpExchange
import services.system.database.DatabaseSession
import services.accounts.api.LoginMessage
import services.accounts.tables.LoginSessionTable
import services.accounts.objects.apiTypes.{LoginRequest,LoginProfile}

/** HTTP Cookie 信任边界，原始令牌不进入数据库和日志。 */
object AccountHttpRoutes:
  private def hash(token: String): String = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes("UTF-8")))
  private def token(e: HttpExchange): String =
    Option(e.getRequestHeaders.getFirst("Cookie")).toList.flatMap(_.split(";")).map(_.trim).find(_.startsWith("bio_session=")).map(_.stripPrefix("bio_session=")).getOrElse("")
  def current(e: HttpExchange,db: DatabaseSession): IO[LoginProfile] =
    db.transaction(c=>LoginSessionTable.find(c,hash(token(e)))).flatMap {
      case Some(p)=>IO.pure(p)
      case None=>IO.raiseError(new SecurityException("请先登录"))
    }
  def handle(path: String,json: Json,e: HttpExchange,db: DatabaseSession): IO[Json] =
    path match
      case "/api/login" =>
        for
          request <- IO.fromEither(json.as[LoginRequest].left.map(_=>new IllegalArgumentException("登录参数不完整")))
          result <- db.transaction { c =>
            LoginMessage(request.username.trim,request.password).plan(c).flatMap { profile =>
              IO.blocking {
                val bytes=new Array[Byte](32);new SecureRandom().nextBytes(bytes)
                Base64.getUrlEncoder.withoutPadding().encodeToString(bytes)
              }.flatMap(t=>LoginSessionTable.insert(c,hash(t),profile.id,Instant.now().plusSeconds(28800)).as((profile,t)))
            }
          }
          _ <- IO(e.getResponseHeaders.add("Set-Cookie","bio_session="+result._2+"; HttpOnly; SameSite=Strict; Path=/; Max-Age=28800"))
        yield result._1.asJson
      case "/api/me" => current(e,db).map(_.asJson)
      case "/api/logout" =>
        db.transaction(c=>LoginSessionTable.delete(c,hash(token(e)))) *>
          IO {e.getResponseHeaders.add("Set-Cookie","bio_session=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0");Json.obj("ok"->Json.True)}
      case _ => IO.raiseError(new IllegalArgumentException("未知账户接口"))

