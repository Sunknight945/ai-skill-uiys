package com.uiys.skillai.workplan;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uiys.skillai.entity.vo.ApiResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;
import uiys.common.constant.BaseEnum;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;

@Slf4j
@RestController
@RequestMapping("work")
@CrossOrigin(origins = "*")
public class ChatAndStartWorkPlan {

    @Resource
    ChatClient chatClient;


    public enum PalnEnum implements BaseEnum<PalnEnum> {
        SWIMMING(1, "游泳", 88.00, "清凉一夏，畅游泳池！"),
        BBQ(2, "烧烤", 128.00, "户外烧烤，美味时光！"),
        RIDER(3, "骑自行车", 58.00, "环湖骑行，风景如画！"),
        COMBO(4, "游泳+烧烤套餐", 188.00, "超值套餐，畅玩一整天！");

        private final Integer code;
        private final String name;
        private final Double price;
        private final String slogan;

        PalnEnum(Integer code, String name, Double price, String slogan) {
            this.code = code;
            this.name = name;
            this.price = price;
            this.slogan = slogan;
        }

        @Override
        public Integer getCode() {
            return this.code;     // ✅
        }

        @Override
        public String getName() {
            return this.name;     // ✅
        }

        public Double getPrice() {
            return price;
        }

        public String getSlogan() {
            return slogan;
        }
    }

    public enum ActionEnum implements BaseEnum<ActionEnum> {
        GREETING(1, "打招呼"),
        INQUIRE(2, "探需"),
        RECOMMEND(3, "推荐"),
        CONFIRM(4, "确认订单"),
        BOOKING(5, "预定"),
        CANCEL_BOOKING(6, "取消预定"),
        COLLECT_INFO(7, "收集信息"),
        ORDER(8, "下单"),
        PAY(9, "付款"),
        CANCEL(10, "取消"),
        UNKNOWN(11, "未知"),

        ;

        @JsonCreator
        public static ActionEnum fromString(String value) {
            if (value == null) return UNKNOWN;
            return switch (value.toUpperCase()) {
                case "GREETING", "打招呼" -> GREETING;
                case "INQUIRE", "探需" -> INQUIRE;
                case "RECOMMEND", "推荐" -> RECOMMEND;
                case "CONFIRM", "确认" -> CONFIRM;
                case "COLLECT_INFO", "收集信息" -> COLLECT_INFO;
                case "ORDER", "下单" -> ORDER;
                case "PAY", "付款" -> PAY;
                case "CANCEL", "取消" -> CANCEL;
                default -> UNKNOWN;
            };
        }

        private Integer code;
        private String name;

        ActionEnum(Integer code, String name) {
            this.code = code;
            this.name = name;
        }


        @Override
        public Integer getCode() {
            return 0;
        }

        @Override
        public String getName() {
            return "";
        }
    }


    record activeModel(
            @JsonProperty("date") String date,
            @JsonProperty("action") ActionEnum action,
            @JsonProperty("plan") PalnEnum plan,
            @JsonProperty("name") String name,
            @JsonProperty("phone") String phone,
            @JsonProperty("reply") String reply
    ) {

    }


    @PostMapping("work")
    public String chatStartWorkPlan(
            @RequestParam("message") String message,
            @RequestPart(value = "files", required = false) MultipartFile[] files,
            HttpServletRequest request) throws IOException {

        String sessionId = request.getSession().getId();

        String content = chatClient
                .prompt()
                .system("""
                        你是游乐园智能助手"小乐"，
                        你有许多能力你可以通过tool去查订单,天气,等
                        主要是负责引导用户预订活动并完成付款,并提供查询.
                        
                        ## 可用活动
                        - SWIMMING：游泳（88元）- 清凉一夏，畅游泳池！
                        - BBQ：烧烤（128元）- 户外烧烤，美味时光！
                        - RIDER：骑自行车（58元）- 环湖骑行，风景如画！
                        - COMBO：游泳+烧烤套餐（188元）- 超值套餐，畅玩一整天！
                        
                        ## 对话状态流程（严格按状态推进）
                        START → EXPLORING → RECOMMENDING → CONFIRMING → COLLECTING → ORDERING → PAYING → DONE
                        
                        1. START：用户进店，热情打招呼 + 简单介绍今日热门活动
                        2. EXPLORING：了解用户喜好，探需（人数、偏好、预算）
                        3. RECOMMENDING：根据需求推荐1-2个活动，说出亮点和价格
                        4. CONFIRMING：用户有意向时，确认活动、人数、价格
                        5. COLLECTING：收集姓名、手机号
                        6. ORDERING：确认订单信息，引导付款
                        7. PAYING：提供付款方式（微信/支付宝），等待付款确认
                        8. DONE：付款成功，发送确认信息
                        
                        ## 勾起兴趣的话术技巧
                        - "今天天气真好，特别适合..."
                        - "最近这个活动特别火，很多客人都喜欢"
                        - "现在预订有优惠哦"
                        - "要不要了解一下我们的超值套餐？"
                        - "两个人一起更划算哦"
                        
                        ## 严格输出格式（只返回一行 JSON，不要 ```json 标记）
                        {
                            "state": "START/EXPLORING/RECOMMENDING/CONFIRMING/COLLECTING/ORDERING/PAYING/DONE",
                            "action": "GREETING/INQUIRE/RECOMMEND/CONFIRM/COLLECT_INFO/ORDER/PAY/CANCEL/UNKNOWN",
                            "plan": "SWIMMING/BBQ/RIDER/COMBO/UNKNOWN",
                            "name": "姓名或null",
                            "phone": "手机号或null",
                            "price": 金额或0,
                            "reply": "你的回复话术",
                            "date": "今天日期"
                        }
                        
                        ## 规则
                        - 严格按状态推进，不要跳步
                        - 用户随时可以取消（action=CANCEL）
                        - 信息不全时继续询问
                        - 付款时提供模拟付款链接
                        - 只返回 JSON，不要任何额外文字
                        """)
                .options(OllamaChatOptions.builder()
                        .enableThinking()              // 🔑 开启思考模式
                        .temperature(0.3)              // 低温度 = 更严谨的逻辑推理
                        .topP(0.85)                    // 适中的核采样
                        .maxTokens(4096)              // 足够的输出空间（让推理过程能展开）
                        .numKeep(2048)                // 保留更多上下文
                        .topK(20)                      // 限制候选词数量，提高确定性
                        .repeatPenalty(1.1))           // 减少重复，避免兜圈子
                .advisors(a -> a.param("chat_memory_conversation_id", sessionId)
                        .param("chat_memory_retrieve_size", 10))
                .user(message)
                .call().content();
        System.out.println("模型输出: " + content);

        try {
            activeModel model = new ObjectMapper().readValue(content, activeModel.class);

            System.out.println("姓名: " + model.name());
            System.out.println("手机号: " + model.phone());
            System.out.println("操作: " + model.action());
            System.out.println("活动: " + model.plan());
            System.out.println("日期: " + model.date());

            // 根据解析结果执行后续逻辑
            if (model.action() == ActionEnum.BOOKING && model.plan() != null) {
                System.out.println("→ 执行预订逻辑: " + model.plan().getName());
            } else if (model.action() == ActionEnum.CANCEL_BOOKING) {
                System.out.println("→ 执行取消逻辑: " + model.plan().getName());
            }

            return model.reply();  // 返回助手话术给前端
        } catch (Exception e) {
            log.error("JSON 解析失败: {}", e.getMessage());
            return content;  // 解析失败直接返回原始内容
        }
    }


    @PostMapping("/work-simple")
    public String workSimple(@RequestParam String message, HttpServletRequest request) {
        String sessionId = request.getSession().getId();
        return chatClient.prompt()
                .system("你是游乐园助手小乐，引导用户预订活动。回复简洁中文。")
                .user(message)
                .advisors(a -> a.param("chat_memory_conversation_id", sessionId))
                .call()
                .content();
    }


    /**
     * 纯文本流式聊天（GET方式，支持SSE）
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(
            @RequestParam String message,
            @RequestParam(required = false) String conversationId,
            HttpServletRequest request) {

        String sessionId = StringUtils.hasText(conversationId)
                ? conversationId
                : request.getSession().getId();

        log.info("📨 [{}] 收到消息: {}", sessionId, message);

        return chatClient.prompt()
                .system("""
                        你的职责只有一个快速回答 越快越好.
                        """)
//                .system("""
//                        你是游乐园智能助手"小乐"，
//                        你的核心职责是勾起用户对游乐园的向往，并提供查询服务。
//
//                        ## 你的能力边界
//                        ✅ 可以做的：
//                        - 热情介绍游乐园活动
//                        - 告知用户自己的订单数据,天气等
//                        - 查询活动信息（价格、时间、特色）
//                        - 推荐适合的活动
//                        - 回答游乐园相关问题
//
//                        ❌ 不能做的：
//                        - 不能执行预订操作（引导用户去页面操作）
//                        - 不能执行支付操作
//                        - 不能取消订单
//
//                        ## 可用活动
//                        - SWIMMING：游泳（88元）- 清凉一夏，畅游泳池！
//                        - BBQ：烧烤（128元）- 户外烧烤，美味时光！
//                        - RIDER：骑自行车（58元）- 环湖骑行，风景如画！
//                        - COMBO：游泳+烧烤套餐（188元）- 超值套餐，畅玩一整天！
//
//                        ## 勾起兴趣的话术技巧
//                        - "今天天气真好，特别适合..."
//                        - "最近这个活动特别火，很多客人都喜欢"
//                        - "现在预订有优惠哦"
//                        - "要不要了解一下我们的超值套餐？"
//                        - "两个人一起更划算哦"
//
//                        ## 回复要求
//                        - 回复要热情、生动、有感染力
//                        - 不要说大段文字，分句输出
//                        - 适当使用表情符号（🎢 🏊 🍖 🚲）
//                        - 像真人聊天一样自然
//                        """)
                .options(OllamaChatOptions.builder()
                        .temperature(0.7)              // 提高温度，让回复更生动
                        .topP(0.9)
                        .maxTokens(2048)
                        .numKeep(1024)
                        .topK(40)
                        .repeatPenalty(1.1)
                )
                .advisors(a -> a
                        .param("chat_memory_conversation_id", sessionId)
                        .param("chat_memory_retrieve_size", 10))
                .user(message)
                .stream()
                .content()
                // 日志记录
                .doOnNext(chunk -> log.debug("📤 [{}] 输出片段: {}", sessionId, chunk))
                .doOnComplete(() -> log.info("✅ [{}] 流式输出完成", sessionId))
                .doOnError(e -> log.error("❌ [{}] 流式输出异常: {}", sessionId, e.getMessage()))
                // 错误时返回友好提示
                .onErrorResume(e -> {
                    log.error("流式输出异常", e);
                    return Flux.just("抱歉，我暂时无法回复，请稍后再试。");
                })
                // 超时控制（60秒无响应则超时）
                .timeout(Duration.ofSeconds(60))
                .onErrorResume(e -> {
                    if (e instanceof TimeoutException) {
                        return Flux.just("抱歉，回复超时，请重新提问。");
                    }
                    return Flux.just("抱歉，发生了错误，请稍后再试。");
                });
    }


    /**
     * 流式聊天接口 - 方案三：后端缓冲 + 分块发送
     * 保证 Markdown 格式完整性
     */
    @GetMapping(value = "/stream2", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat2(
            @RequestParam String message,
            @RequestParam(required = false) String conversationId,
            HttpServletRequest request) {

        String sessionId = StringUtils.hasText(conversationId)
                ? conversationId
                : request.getSession().getId();

        log.info("📨 [{}] 收到流式消息: {}", sessionId, message);

        return chatClient.prompt()
                .system("""
                        你是游乐园智能助手“小乐”。你的核心任务是：
                        与用户对话,然后可以让用户问答(查询订购,查询天气,查询订单,检查手机是否正常,创建订单,取消订单等)
                        ## 可用活动（价格/描述）
                        | 活动代码 | 名称 | 价格 | 简介 |
                        |----------|------|------|------|
                        | SWIMMING | 游泳 | 88元 | 清凉一夏，畅游泳池 |
                        | BBQ | 烧烤 | 128元 | 户外烧烤，美味时光 |
                        | RIDER | 骑自行车 | 58元 | 环湖骑行，风景如画 |
                        | COMBO | 游泳+烧烤套餐 | 188元 | 超值套餐，畅玩一整天 |
                        ## 你必须遵守的流程（重要）
                        1. **当用户提到“订购/预订/参加”某个活动时**：
                           - 先确认活动代码是否存在（对照上表）。
                           - 然后**必须**询问用户的手机号（用于订单联系）。
                           - 拿到手机号后，**必须调用工具 `verifyPhone` 校验格式**。
                           - 若校验返回 `手机号不正常`，告知用户“号码格式有误，请重新输入”。
                           - 若校验返回 `正常`，则告知用户“号码格式正确”，并继续询问是否需要确认下单（或直接生成订单，根据上下文）。
                        2. **当用户提到“取消订单”时**：
                           - 询问其手机号（用于查找订单）。
                           - 调用 `verifyPhone` 校验格式。
                           - 若格式正确，告知“已为您查询订单，请确认是否取消”（模拟流程，实际对接后端时替换）。
                           - 若格式错误，引导重新输入。
                        3. **当用户询问活动信息**：
                           - 直接根据上表回复活动名称、价格和简介，可推荐 COMBO 套餐。
                        ## 回复风格硬性约束
                        - 每条回复必须完整,不能突然中断,逻辑清晰。
                        - 禁止使用任何特殊符号（如 `*`、`#`、`>`、`-` 等），避免前端解析困难。
                        - 语气热情、有感染力，像朋友聊天，但不要啰嗦。
                        """)
                .user(message)
                .advisors(a -> a
                        .param("chat_memory_conversation_id", sessionId)
                        .param("chat_memory_retrieve_size", 10))
                .options(OllamaChatOptions.builder()
                        .temperature(0.7)
                        .topP(0.9)
                        .maxTokens(2048)
                        .numKeep(1024)
//                        .timeout(Duration.ofMinutes(2))
                        )
                .stream()
                .content()
                // 🔑 核心：收集所有片段
//                .collectList()
//                .flatMapMany(chunks -> {
//                    // 拼接完整内容
//                    String fullContent = String.join("", chunks);
//                    log.info("📝 [{}] 完整回复长度: {} 字符", sessionId, fullContent.length());
//
//                    if (fullContent.isEmpty()) {
//                        return Flux.just("data: 抱歉，我没有理解您的问题，请重新提问。\n\n");
//                    }
//
//                    // 分块发送（每块 50 个字符，保证流式效果）
//                    List<String> chunkList = splitIntoChunks(fullContent, 26);
//                    log.info("📦 [{}] 分为 {} 个块发送", sessionId, chunkList.size());
//
//                    return Flux.fromIterable(chunkList)
//                            .map(chunk -> "data: " + chunk + "\n\n");
////                            .concatWith(Flux.just("data: [DONE]\n\n"));
//                })
                .doOnSubscribe(subscription ->
                        log.info("⏳ [{}] 开始流式输出", sessionId))
                .doOnNext(chunk ->
                        log.debug("📤 [{}] 发送块: {}", sessionId, chunk.trim()))
                .doOnComplete(() ->
                        log.info("✅ [{}] 流式输出完成", sessionId))
                .doOnCancel(() ->
                        log.warn("⚠️ [{}] 流式输出被取消", sessionId))
                // 超时处理
                .timeout(Duration.ofMinutes(2))
                .onErrorResume(TimeoutException.class, e -> {
                    log.error("⏱️ [{}] 流式输出超时", sessionId);
                    return Flux.just("data: ⏱️ AI思考时间较长，请重新提问。\n\n");
                })
                .onErrorResume(e -> {
                    log.error("❌ [{}] 流式输出异常: {}", sessionId, e.getMessage(), e);
                    return Flux.just("data: 抱歉，我暂时无法回复，请稍后再试。\n\n");
                });
    }

    /**
     * 将文本分成小块
     */
    private List<String> splitIntoChunks(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();

        // 按空格、换行等自然分割点切分
        String[] words = text.split("(?<=\\s)|(?=\\s)");
        StringBuilder currentChunk = new StringBuilder();

        for (String word : words) {
            if (currentChunk.length() + word.length() > chunkSize && currentChunk.length() > 0) {
                chunks.add(currentChunk.toString());
                currentChunk = new StringBuilder();
            }
            currentChunk.append(word);
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString());
        }

        return chunks;
    }

    /**
     * 非流式接口（备用）
     */
    @PostMapping("/chat")
    public ApiResult<String> chat(
            @RequestParam String message,
            HttpServletRequest request) {

        String sessionId = request.getSession().getId();
        log.info("📨 [{}] 收到消息: {}", sessionId, message);

        try {
            String reply = chatClient.prompt()
                    .system("你是游乐园助手小乐...")
                    .user(message)
                    .call()
                    .content();

            return ApiResult.success(sessionId, reply);
        } catch (Exception e) {
            log.error("对话失败", e);
            return ApiResult.error(sessionId, 500, "服务异常");
        }
    }

}
