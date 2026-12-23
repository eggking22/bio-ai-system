package services.system.routes
import services.knowledge.routes.KnowledgeRoutes
import services.questions.routes.QuestionsRoutes

/** 全局只注册已实现的消息，服务模块各自负责解码与消息构造。 */
object APIMessageRouter:
  val apiMessages = KnowledgeRoutes.apiMessages ++ QuestionsRoutes.apiMessages
