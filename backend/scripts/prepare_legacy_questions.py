"""一次性只读提取旧库，按逐题模板生成可审核的单句判断题；不在数据库事务内解析文件。"""
import json,re,sqlite3
from pathlib import Path
from datetime import datetime,timezone
root=Path(__file__).resolve().parents[2]
source=Path("D:/openclaw/workspace-agent-2/bio-ai-system2.0/bio-ai-system/data/questions.db")
db=sqlite3.connect(source.as_uri()+"?mode=ro",uri=True)
db.row_factory=sqlite3.Row
rows=[dict(r) for r in db.execute("SELECT * FROM questions ORDER BY id")]
links=[dict(r) for r in db.execute("SELECT * FROM question_nodes")]
# {o} 是原选项内容；对可独立阅读的陈述保留其内容，对短语补齐主语和条件。
templates={
2:"在一个心动周期中，房室瓣处于关闭状态的时期是{o}",
3:"分泌褪黑素的内分泌细胞位于{o}",
5:"将实验动物分组并分别给予生理盐水和待研究激素以比较代谢速率的研究方法属于{o}",
6:"人体在炎热环境下的{o}不属于增加散热的调节方式",
7:"{o}不属于机体维持内环境稳态的范畴",
8:"人体生理功能的主要调节方式是{o}",
9:"{o}需要消耗ATP能量",
10:"神经细胞兴奋时动作电位的产生主要依赖于{o}",
11:"肌细胞收缩的基本机制是{o}",
12:"{o}与G蛋白偶联受体（GPCR）无关",
13:"感染患者白细胞计数显著升高且中性粒细胞比例明显升高最可能提示{o}",
15:"AB型血者的血清中不存在{o}",
16:"对于血清中存在抗B抗体的A型血受血者，最适合输注的血液类型是{o}",
17:"右心房和右心室之间唯一的连接通道是{o}",
18:"在动脉、毛细血管、静脉和微动脉中，管壁弹性最大的是{o}",
19:"肾上腺素引起家兔心率增加主要归因于其激活心脏的{o}",
20:"肾脏毛细血管前括约肌的主要功能是{o}",
21:"肺通气的动力来源是{o}",
22:"血液中CO2浓度升高会引起{o}",
23:"血红蛋白在肺部与氧气结合后其携带氧的能力会{o}",
24:"{o}在血液中的运输以物理溶解为主",
25:"验证低纤维饮食通过影响肠屏障功能导致产丁酸菌减少的合适方法是{o}",
26:"胃大部切除且胃酸分泌显著减少的患者服用含消化酶和胆盐的制剂最可能仍无法有效解决{o}",
31:"Compared with a high-fat meal under the same cold conditions, a high-carbohydrate meal is more likely to cause {o}",
33:"当某非蛋白质物质的清除率等于肾小球滤过率时，其清除主要依赖{o}",
34:"在肾小球滤过率、肾血流量和髓质渗透压梯度均正常但水重吸收下降时，尿液变化最可能是{o}",
35:"评估禁水状态下正常大鼠和小鼠尿液浓缩能力的关键指标是{o}",
36:"人体处于寒冷环境时会出现{o}",
37:"{o}会导致视紫红质异构化速率降低",
38:"听阈在声波频率低于4000Hz时随频率增加而降低而高于4000Hz时升高的现象最符合{o}",
39:"{o}时椭圆囊耳石对毛细胞纤毛的刺激会增强",
40:"{o}会使嗅觉受体介导的G蛋白—AC信号通路失活",
41:"对于10Hz与100Hz刺激下原放电频率分别为50Hz和150Hz的感觉神经元，阻断钠离子通道后将{o}",
42:"胸部以下脊髓完全截断而脑功能正常的患者最可能{o}",
43:"食物与铃声反复配对后铃声单独引起唾液分泌的现象称为{o}",
44:"慢波睡眠期间暂时抑制GABA释放最可能使受试者进入{o}",
45:"下丘脑分泌的TRH作用于{o}以促进甲状腺激素分泌",
46:"血钙过低时促进骨钙溶出以提高血钙浓度的激素是{o}",
47:"胰岛中分泌胰高血糖素的细胞是{o}",
48:"肾上腺皮质分泌的主要调节水盐代谢和糖代谢的激素是{o}",
49:"精子产生和成熟过程中的{o}阶段发生于睾丸曲细精管内",
50:"女性排卵后形成的黄体主要功能是{o}",
51:"男性性兴奋时导致阴茎勃起的直接原因是{o}",
52:"人体生长发育中主要促进生长板软骨细胞增殖和骨化的激素是{o}",
53:"老年人体内的{o}会导致基础代谢率下降",
54:"长期补充以延缓实验小鼠衰老的特定维生素最可能是{o}",
55:"线粒体有氧呼吸过程中[H]的正确转移途径是{o}",
56:"有效滤过压的形成主要涉及{o}",
59:"神经纤维某点受到足够强度刺激后产生的动作电位{o}",
60:"根据超速驱动阻抑原理，暂时中断人工起搏以避免心搏骤停的操作应是{o}",
64:"剧烈运动导致CO₂产生增加时，{o}",
65:"急性失血导致动脉血压下降并触发压力感受性反射时，{o}",
67:"进食高糖食物后血糖升高时，{o}",
68:"平静呼吸者屏气并随时间延长血液CO₂升高时，{o}"
}
negative_statement_ids={14,62}
questions=[];assignments=[];mapping=[];issues=[];corrections=[]
for r in rows:
 try: options=json.loads(r["options"])
 except json.JSONDecodeError:
  options=dict(re.findall(r"(?m)^([A-Z])[.、]\s*(.*?)(?=\n[A-Z][.、]|\Z)",r["options"],re.S))
 assert isinstance(options,dict) and options, r["id"]
 assert set(r["answer"])<=set(options),r["id"]
 for letter,option in options.items():
  o=re.sub(r"\s+"," ",option).strip().rstrip("。.!！")
  if r["id"]==25:
   o=o.replace("A组","高纤维饮食组").replace("B组","低纤维饮食组")
  statement=templates.get(r["id"],"{o}").format(o=o)
  previous=statement.replace("；","，").replace(";","，").replace("。","，").rstrip("，")+"。"
  if r["id"]==1 and letter=="A":
   statement="心肌与消化道肌肉同属平滑肌"
  if r["id"]==41:
   frequencies=re.findall(r"降至(\d+)Hz",o)
   assert len(frequencies)==2
   statement=f"对于10Hz与100Hz刺激下原放电频率分别为50Hz和150Hz的感觉神经元，阻断钠离子通道后两种刺激对应的放电频率组合为（{frequencies[0]}Hz，{frequencies[1]}Hz）"
  statement=statement.replace("；","，").replace(";","，").replace("。","，").rstrip("，") + "。"
  answer=letter in r["answer"]
  if r["id"] in negative_statement_ids: answer=not answer
  new_id=100000+r["id"]*100+ord(letter)-64
  if previous!=statement:
   corrections.append({"questionId":{"value":new_id},"before":previous,"after":statement})
   issues.append({"legacyId":r["id"],"option":letter,"reason":"已改写为一个判断目标；答案仍待学科审核"})
  def instant(v):
   if not v:return None
   return datetime.fromisoformat(v).replace(tzinfo=timezone.utc).isoformat().replace("+00:00","Z")
  note=f"旧题 #{r['id']} 选项 {letter} 改写；答案沿用旧题键值并按题干正负转换，尚未经学科审核。"
  q={"id":{"value":new_id},"content":{"body":{"statement":statement,"answer":answer},"explanation":note+"\n"+(r["explanation"] or ""),"difficulty":r["difficulty"],"cognitiveLevel":"l0"},"provenance":{"source":r["source"],"sourceFile":r["source_file"],"examName":None,"year":None,"textbookChunkIds":[]},"quality":r["quality_level"],"reviewStatus":"pending","createdAt":instant(r["created_at"]),"updatedAt":None}
  questions.append(q)
  for l in links:
   if l["question_id"]==r["id"]:
    assignments.append({"questionId":{"value":new_id},"nodeId":{"value":l["node_id"]},"confidence":l["confidence"]})
  mapping.append({"legacyId":r["id"],"option":letter,"questionId":new_id,"statement":statement,"answer":answer})
out=root/"backend/src/main/resources"
for name,data in [("migrated-questions",questions),("migrated-question-nodes",assignments),("migration-corrections",corrections)]:
 (out/(name+".json")).write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding="utf8")
(root/"docs/question-migration-map.json").write_text(json.dumps(mapping,ensure_ascii=False,indent=2),encoding="utf8")
(root/"docs/question-migration-issues.json").write_text(json.dumps(issues,ensure_ascii=False,indent=2),encoding="utf8")
print(json.dumps({"original":len(rows),"questions":len(questions),"links":len(assignments),"reviewIssues":len(issues)}))
