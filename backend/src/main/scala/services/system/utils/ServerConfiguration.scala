package services.system.utils
import java.nio.file.Path
import services.system.objects.ServerConfig
object ServerConfiguration:
  private[system] def load: ServerConfig =
    val port = sys.env.getOrElse("BIO_PORT","8000").toInt
    require(port > 0 && port <= 65535,"BIO_PORT 必须在 1–65535")
    ServerConfig(port,sys.env.getOrElse("BIO_SERVE_FRONTEND","true").toBoolean,
      Path.of(sys.env.getOrElse("BIO_PROJECT_ROOT","..")).toAbsolutePath.normalize())

