package services.system.utils
import cats.effect.{IO,Resource}
import cats.effect.unsafe.implicits.global
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.file.Files
import java.util.concurrent.Executors
import io.circe.Json
import io.circe.parser.parse
import services.system.database.DatabaseSession
import services.system.objects.ServerConfig
import services.system.routes.APIMessageRouter

/** HTTP 传输边界：统一路由、错误响应和请求日志，不包含 SQL。 */
object HttpApiServer:
  private[system] def serve(config: ServerConfig, bank: DatabaseSession, learning: DatabaseSession): IO[Unit] =
    Resource.make(IO.blocking {
        val server=HttpServer.create(new InetSocketAddress("127.0.0.1",config.port),0)
        val pool=Executors.newFixedThreadPool(8)
        server.setExecutor(pool)
        val frontendRoot=config.projectRoot.resolve("frontend")
        server.createContext("/", exchange => {
          def respond(status: Int, data: Array[Byte], mime: String): Unit =
            exchange.getResponseHeaders.set("Content-Type",mime)
            exchange.sendResponseHeaders(status,data.length.toLong)
            val out=exchange.getResponseBody
            try out.write(data) finally out.close()
          def json(status: Int, value: Json): Unit = respond(status,value.noSpaces.getBytes("UTF-8"),"application/json; charset=utf-8")
          val requestId=java.util.UUID.randomUUID().toString
          val started=System.nanoTime()
          exchange.getResponseHeaders.set("X-Request-Id",requestId)
          exchange.getResponseHeaders.set("Cache-Control","no-store")
          try
            val path=exchange.getRequestURI.getPath
            if path == "/health/live" then json(200,Json.obj("status"->Json.fromString("alive")))
            else if path == "/health" then
              bank.transaction(services.system.api.HealthMessage().plan).unsafeRunSync()
              learning.transaction(services.system.api.HealthMessage().plan).unsafeRunSync()
              json(200,Json.obj("status"->Json.fromString("ok")))
            else if Set("/api/login","/api/me","/api/logout").contains(path) then
              require(exchange.getRequestMethod=="POST","请使用 POST")
              val bytes=exchange.getRequestBody.readNBytes(8193)
              if bytes.length>8192 then throw new java.nio.BufferOverflowException()
              val payload=parse(new String(bytes,"UTF-8")).fold(_=>throw new IllegalArgumentException("无效 JSON"),identity)
              json(200,services.accounts.routes.AccountHttpRoutes.handle(path,payload,exchange,bank).unsafeRunSync())
            else if path.startsWith("/api/") then
              val profile=services.accounts.routes.AccountHttpRoutes.current(exchange,bank).unsafeRunSync()
              if exchange.getRequestMethod != "POST" then json(405,Json.obj("error"->Json.fromString("请使用 POST")))
              else
                val name=path.stripPrefix("/api/")
                if Set("generatequestion","savegeneratedquestions","listgenerationmaterials","savechunknodes","classifychunknodes").contains(name) then
                  if profile.role != services.accounts.objects.AccountRole.Teacher then json(403,Json.obj("error"->Json.fromString("仅教师可使用题目生成")))
                  else
                    val bytes=exchange.getRequestBody.readNBytes(1048577)
                    if bytes.length>1048576 then throw new java.nio.BufferOverflowException()
                    val payload=parse(new String(bytes,"UTF-8")).fold(e=>throw new IllegalArgumentException(e.message),identity)
                    json(200,services.questions.objects.generation.routes.GenerationRoutes.handle(name,payload,bank,config.projectRoot).unsafeRunSync())
                else if name=="reviewquestion" then
                  val bytes=exchange.getRequestBody.readNBytes(1048577)
                  if bytes.length>1048576 then throw new java.nio.BufferOverflowException()
                  val payload=parse(new String(bytes,"UTF-8")).fold(e=>throw new IllegalArgumentException(e.message),identity)
                  json(200,services.review.routes.ReviewRoutes.handle(payload,profile.id,bank).unsafeRunSync())
                else if services.exams.routes.ExamsRoutes.names.contains(name) then
                  val bytes=exchange.getRequestBody.readNBytes(1048577)
                  if bytes.length>1048576 then throw new java.nio.BufferOverflowException()
                  val payload=parse(new String(bytes,"UTF-8")).fold(e=>throw new IllegalArgumentException(e.message),identity)
                  json(200,services.exams.routes.ExamsRoutes.handle(name,payload,profile,bank).unsafeRunSync())
                else if services.textbooks.routes.TextbooksRoutes.names.contains(name) then
                  val bytes=exchange.getRequestBody.readNBytes(1048577)
                  if bytes.length>1048576 then throw new java.nio.BufferOverflowException()
                  val payload=parse(new String(bytes,"UTF-8")).fold(e=>throw new IllegalArgumentException(e.message),identity)
                  json(200,services.textbooks.routes.TextbooksRoutes.handle(name,payload,bank,config.projectRoot).unsafeRunSync())
                else APIMessageRouter.apiMessages.get(name) match
                  case None => json(404,Json.obj("error"->Json.fromString("接口不存在")))
                  case Some(action) =>
                    val bytes=exchange.getRequestBody.readNBytes(1048577)
                    if bytes.length>1048576 then throw new java.nio.BufferOverflowException()
                    val payload=parse(new String(bytes,"UTF-8")).fold(e=>throw new IllegalArgumentException(e.message),identity)
                    json(200,bank.transaction(c=>action(payload,c)).unsafeRunSync())
            else if !config.serveFrontend then json(404,Json.obj("error"->Json.fromString("后端仅提供 API；开发页面请访问 8000 端口")))
            else
              val app=if path.startsWith("/student/") then "student" else "teacher"
              val frontend=frontendRoot.resolve(app).resolve("dist")
              val relative=path.stripPrefix("/"+app).stripPrefix("/")
              val file=if Set("","login","graph","question-bank","textbook-search","question-generation","textbook-generation","chunk-generation","graph-generation","exams").contains(relative) then frontend.resolve("index.html") else frontend.resolve(relative).normalize()
              if !file.startsWith(frontend) || !Files.isRegularFile(file) then json(404,Json.obj("error"->Json.fromString("页面不存在，请先构建 frontend")))
              else
                val mime=if file.toString.endsWith(".js") then "text/javascript" else if file.toString.endsWith(".css") then "text/css" else "text/html; charset=utf-8"
                respond(200,Files.readAllBytes(file),mime)
          catch
            case e: services.system.api.ForbiddenException => json(403,Json.obj("error"->Json.fromString(e.getMessage)))
            case e: SecurityException => json(401,Json.obj("error"->Json.fromString(e.getMessage)))
            case _: java.nio.BufferOverflowException => json(413,Json.obj("error"->Json.fromString("请求体超过 1 MiB")))
            case _: UnsupportedOperationException => json(501,Json.obj("error"->Json.fromString("此功能尚未实现")))
            case _: java.sql.SQLTransientException => json(503,Json.obj("error"->Json.fromString("数据库暂不可用，请重试")))
            case e: IllegalArgumentException => json(400,Json.obj("error"->Json.fromString(e.getMessage)))
            case e: Throwable =>
              val detail=Option(e.getMessage).getOrElse("").replaceAll("(?i)(bearer\\s+)[^\\s]+","$1[redacted]").take(240)
              System.err.println(s"请求 $requestId 失败：${e.getClass.getSimpleName}: $detail")
              val publicMessage=if exchange.getRequestURI.getPath=="/api/generatequestion" then
                Option(e.getMessage).filter(_.nonEmpty).getOrElse("模型服务请求失败，请检查模型和服务配置")
              else "服务处理失败"
              json(500,Json.obj("error"->Json.fromString(publicMessage)))
          finally
            println(s"request=$requestId method=${exchange.getRequestMethod} path=${exchange.getRequestURI.getPath} durationMs=${(System.nanoTime()-started)/1000000}")
            exchange.close()
        })
        server.start()
        println(s"HTTP 服务已就绪：http://127.0.0.1:${config.port}；数据库初始化完成")
        (server,pool)
      }) { case (s,p) => IO.blocking { s.stop(0); p.shutdown(); () } }.use(_=>IO.never)
