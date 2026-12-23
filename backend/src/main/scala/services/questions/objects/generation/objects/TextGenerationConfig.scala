package services.questions.objects.generation.objects
/** TokenHub 兼容 OpenAI API 的服务配置；API key 由环境变量注入，不序列化到 API。 */
final case class TextGenerationConfig(apiKey: String,baseUrl: String,model: String,region: String,timeoutSeconds: Int,maxOutputTokens: Int)
