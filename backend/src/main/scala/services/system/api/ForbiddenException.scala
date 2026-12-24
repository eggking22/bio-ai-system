package services.system.api
/** 已登录但无业务访问权限，HTTP 映射为 403。 */
final class ForbiddenException(message:String) extends RuntimeException(message)
