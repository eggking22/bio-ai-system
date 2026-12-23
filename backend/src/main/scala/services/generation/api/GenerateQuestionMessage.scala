// 消息结构已定义；业务执行将在对象审核后实现。
// 取材→LLM IO→解码→纯校验；不在数据库写事务中等待网络。
package services.generation.api

import services.generation.objects.GeneratedQuestion
import services.generation.objects.GenerationSpec

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

final case class GenerateQuestionMessage(spec: GenerationSpec) extends APIMessage[GeneratedQuestion]:
  override def plan(connection: Connection): IO[GeneratedQuestion] =
    IO.raiseError(new UnsupportedOperationException("GenerateQuestionMessage 的业务逻辑尚未实现"))
