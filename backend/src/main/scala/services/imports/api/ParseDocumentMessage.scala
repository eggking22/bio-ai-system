// 消息结构已定义；业务执行将在对象审核后实现。
// 校验上传引用；解析/OCR 副作用后返回预览。
package services.imports.api

import services.imports.objects.ParsedQuestionDraft

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

final case class ParseDocumentMessage(fileReference: String) extends APIMessage[List[ParsedQuestionDraft]]:
  override def plan(connection: Connection): IO[List[ParsedQuestionDraft]] =
    IO.raiseError(new UnsupportedOperationException("ParseDocumentMessage 的业务逻辑尚未实现"))
