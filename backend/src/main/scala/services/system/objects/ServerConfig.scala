package services.system.objects
/** HTTP 配置；开发模式由 Vite 托管页面，后端只提供 API。 */
final case class ServerConfig(port: Int, serveFrontend: Boolean, projectRoot: java.nio.file.Path)

