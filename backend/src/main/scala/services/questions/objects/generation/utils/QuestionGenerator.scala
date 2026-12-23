package services.questions.objects.generation.utils

import cats.effect.IO
import io.circe.{Decoder,Json}
import io.circe.generic.semiauto.deriveDecoder
import io.circe.parser.decode
import java.net.URI
import java.net.http.{HttpClient,HttpRequest,HttpResponse}
import java.nio.file.{Files,Path}
import scala.concurrent.duration.*
import services.questions.objects.generation.objects.*
import services.questions.objects.generation.objects.apiTypes.*
import services.questions.objects.question.QuestionBody
import services.knowledge.objects.apiTypes.GraphNode

private[generation] object QuestionGenerator:
  private final case class ModelQuestion(statement:String,answer:Boolean,explanation:String)
  private object ModelQuestion:
    given Decoder[ModelQuestion]=deriveDecoder
  private final case class ModelResponse(questions:List[ModelQuestion])
  private object ModelResponse:
    given Decoder[ModelResponse]=deriveDecoder

  def generate(request:GenerateQuestionsRequest,root:Path,nodes:List[GraphNode]):IO[GenerateQuestionsResponse] =
    IO.raiseWhen(request.count<1 || request.count>30)(new IllegalArgumentException("生成数量需为 1–30"))
      *> IO.raiseWhen(request.spec.material.text.trim.isEmpty || request.spec.material.text.length>30000)(new IllegalArgumentException("素材需为 1–30000 字"))
      *> IO.blocking(loadConfig(root)).flatMap(config=>callModel(config,request).flatMap(drafts=>classifyNodes(config,drafts,nodes)))

  private def loadConfig(root:Path):TextGenerationConfig =
    val env=root.resolve(".env")
    if Files.isRegularFile(env) then
      Files.readAllLines(env).toArray(new Array[String](0)).foreach { line =>
        val text=line.trim
        if text.nonEmpty && !text.startsWith("#") then
          val i=text.indexOf('=')
          if i>0 then sys.props.getOrElseUpdate("bio.env."+text.take(i).trim,text.drop(i+1).trim.stripPrefix("\"").stripSuffix("\""))
      }
    def value(name:String)=sys.env.get(name).orElse(sys.props.get("bio.env."+name)).getOrElse("")
    val config=TextGenerationConfig(value("TOKENHUB_API_KEY"),value("TOKENHUB_BASE_URL") match
      case ""=>"https://tokenhub.tencentmaas.com/v1"
      case x=>x,
      value("TOKENHUB_MODEL"),value("TOKENHUB_REGION") match
        case ""=>"ap-guangzhou"
        case x=>x,120,8192)
    require(config.apiKey.nonEmpty,"请在项目根目录 .env 中填写 TOKENHUB_API_KEY")
    require(config.model.nonEmpty,"请在 .env 中填写 TOKENHUB_MODEL")
    config

  private def callModel(config:TextGenerationConfig,request:GenerateQuestionsRequest):IO[GenerateQuestionsResponse] =
    val prompt=s"""根据给定生物学素材，生成恰好 ${request.count} 道单句判断题。每题只有一个可判断的陈述，答案必须为 JSON 布尔值；解析说明判定依据，不引入素材之外的不确定事实。难度：${request.spec.difficulty}；认知层级：${request.spec.cognitiveLevel}。
只返回 JSON 对象：{"questions":[{"statement":"...","answer":true,"explanation":"..."}]}。
素材：
${request.spec.material.text}"""
    val body=Json.obj("model"->Json.fromString(config.model),"temperature"->Json.fromDoubleOrNull(0.4),
      "max_tokens"->Json.fromInt(config.maxOutputTokens),"response_format"->Json.obj("type"->Json.fromString("json_object")),
      "messages"->Json.arr(Json.obj("role"->Json.fromString("system"),"content"->Json.fromString("你是严谨的生物竞赛判断题命题助手。")),
        Json.obj("role"->Json.fromString("user"),"content"->Json.fromString(prompt))))
    IO.interruptible {
      val http=HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(15)).build()
      val req=HttpRequest.newBuilder(URI.create(config.baseUrl.stripSuffix("/")+"/chat/completions"))
        .timeout(java.time.Duration.ofSeconds(config.timeoutSeconds)).header("Authorization","Bearer "+config.apiKey)
        .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body.noSpaces)).build()
      val response=http.send(req,HttpResponse.BodyHandlers.ofString())
      if response.statusCode()!=200 then throw new IllegalStateException(s"TokenHub 请求失败，HTTP ${response.statusCode()}")
      val json=io.circe.parser.parse(response.body()).fold(throw _,identity)
      val content=json.hcursor.downField("choices").downN(0).downField("message").get[String]("content").fold(throw _,identity)
      val parsed=decode[ModelResponse](content).fold(throw _,identity)
      require(parsed.questions.size==request.count,s"模型返回 ${parsed.questions.size} 题，要求 ${request.count} 题")
      GenerateQuestionsResponse(parsed.questions.map(q=>{
        require(QuestionBody.validate(QuestionBody(q.statement,q.answer)).isRight,"模型返回空题干")
        require(q.explanation.trim.nonEmpty,"模型返回空解析")
        GeneratedQuestion(services.questions.objects.question.QuestionContent(
          QuestionBody(q.statement,q.answer),Some(q.explanation),request.spec.difficulty,request.spec.cognitiveLevel),
          Nil)
      }))
    }.timeout(config.timeoutSeconds.seconds)

  private final case class NodeMapping(nodeIds:List[String])
  private object NodeMapping:
    given Decoder[NodeMapping]=deriveDecoder
  private final case class MappingResponse(mappings:List[NodeMapping])
  private object MappingResponse:
    given Decoder[MappingResponse]=deriveDecoder

  /** 中文教材标题常是正文长句的子片段；二字窗口比整词包含更适合节点召回。 */
  private def nodeTerms(value:String):Set[String] =
    val normalized=value.toLowerCase(java.util.Locale.ROOT).replaceAll("[\\s，。；：、（）()《》“”‘’·,.!?！？]+","")
    val han="(?U)[\\p{IsHan}]+".r.findAllIn(normalized).flatMap { run =>
      if run.length<2 then Iterator.empty else (0 to run.length-2).iterator.map(i=>run.substring(i,i+2))
    }.toSet
    val words="[a-z0-9]{3,}".r.findAllIn(normalized).toSet
    han ++ words

  private def nodeScores(statement:String,nodes:List[GraphNode]):List[(GraphNode,Int)] =
    val terms=nodeTerms(statement)
    nodes.map { n =>
      val metadata=nodeTerms(n.name+" "+n.sectionCode+" "+n.tags.mkString(" "))
      val score=(terms intersect metadata).size
      (n,score)
    }.filter(_._2>0).sortBy(x=>(-x._2,x._1.depth,x._1.name))

  private def classifyNodes(config:TextGenerationConfig,result:GenerateQuestionsResponse,nodes:List[GraphNode]):IO[GenerateQuestionsResponse] =
    if result.questions.isEmpty || nodes.isEmpty then IO.pure(result)
    else
      val ranked=result.questions.flatMap(q=>nodeScores(q.content.body.statement,nodes).take(20))
        .groupMapReduce(_._1)(x=>x._2)(_+_).toList.sortBy(x=>(-x._2,x._1.depth,x._1.name))
      val candidates=ranked.take(80).map(_._1)
      val scoreByStatement=result.questions.map(q=>q.content.body.statement->nodeScores(q.content.body.statement,nodes)).toMap
      if candidates.isEmpty then IO.pure(result)
      else IO.interruptible {
        val catalog=candidates.map(n=>s"${n.id}: ${n.name} [${n.domain}]").mkString("\n")
        val items=Json.fromValues(result.questions.map(q=>Json.obj("statement"->Json.fromString(q.content.body.statement)))).noSpaces
        val prompt=s"""将每道题映射到 0–3 个最相关知识节点。只选清单中准确 ID；无明确关联返回空数组。按输入题目顺序返回。
节点：\n${catalog}\n题目：\n${items}\n只返回 {"mappings":[{"nodeIds":[]}]}，每题对应一个 mappings 项。"""
        val body=Json.obj("model"->Json.fromString(config.model),"temperature"->Json.fromDoubleOrNull(0.1),
          "max_tokens"->Json.fromInt(2048),"response_format"->Json.obj("type"->Json.fromString("json_object")),
          "messages"->Json.arr(Json.obj("role"->Json.fromString("user"),"content"->Json.fromString(prompt))))
        val http=HttpClient.newHttpClient()
        val req=HttpRequest.newBuilder(URI.create(config.baseUrl.stripSuffix("/")+"/chat/completions")).timeout(java.time.Duration.ofSeconds(config.timeoutSeconds))
          .header("Authorization","Bearer "+config.apiKey).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body.noSpaces)).build()
        val response=http.send(req,HttpResponse.BodyHandlers.ofString())
        if response.statusCode()!=200 then throw new IllegalStateException(s"知识节点分类失败，HTTP ${response.statusCode()}")
        val raw=io.circe.parser.parse(response.body()).fold(throw _,identity).hcursor.downField("choices").downN(0).downField("message").get[String]("content").fold(throw _,identity)
        val mappings=decode[MappingResponse](raw).fold(throw _,identity).mappings
        require(mappings.size==result.questions.size,"节点分类结果数量不匹配")
        result.copy(questions=result.questions.zip(mappings).map { (q,m) =>
          val valid=m.nodeIds.distinct.filter(id=>candidates.exists(_.id==id))
          // 模型漏回节点时，以词面最高分作建议，仍交由教师逐题取消确认。
          val selected=if valid.nonEmpty then valid else scoreByStatement(q.content.body.statement).take(3).map(_._1.id)
          q.copy(suggestedNodeIds=selected.map(services.knowledge.objects.NodeId(_)))
        })
      }.timeout(config.timeoutSeconds.seconds)
