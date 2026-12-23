package services.system.database

/** 数据库连接配置；密码仅通过环境变量注入，不写入日志。 */
final case class DatabaseConfig(
  jdbcUrl: String,
  username: String,
  password: String,
  driver: String,
  maximumPoolSize: Int = 4,
  busyTimeoutMs: Int = 5000
)
object DatabaseConfig:
  def fromEnvironment(prefix: String, filename: String): DatabaseConfig =
    DatabaseConfig(
      sys.env.getOrElse(prefix + "_JDBC_URL",
        "jdbc:sqlite:" + java.nio.file.Path.of(sys.env.getOrElse("BIO_PROJECT_ROOT",".."),"data",filename).toAbsolutePath.normalize()),
      sys.env.getOrElse(prefix + "_USERNAME", ""),
      sys.env.getOrElse(prefix + "_PASSWORD", ""),
      sys.env.getOrElse(prefix + "_DRIVER", "org.sqlite.JDBC")
    )

