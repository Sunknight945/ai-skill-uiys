package com.uiys.skillai.modelconfig;

import com.uiys.skillai.entity.CustomerChatRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LogAndRecordAdvisor implements CallAdvisor, StreamAdvisor {


    @Resource
    ChatRecordAsyncStore chatRecordAsyncStore;

    @Override
    public String getName() {
        return "日志及对话内容记录advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        long startTime = System.currentTimeMillis();
        String userMessage = request.prompt().getUserMessage().getText();

        // 执行后续链（包括实际模型调用）
        ChatClientResponse response = chain.nextCall(request);

        // 提取响应数据
        String answer = null;
        try {
            assert response.chatResponse() != null;
            answer = response.chatResponse().toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        long costTime = System.currentTimeMillis() - startTime;

        // 构建记录
        CustomerChatRecord record = new CustomerChatRecord();
        record.setAsk(userMessage);
        record.setCostTime(System.currentTimeMillis() - startTime);

        // 从请求上下文获取业务信息
        // 建议实现为从 SecurityContext/ThreadLocal 获取
        record.setUserId("getCurrentUserId");
        record.setIp(getClientIp());
        record.setSessionId(getCurrentSessionId());
        record.setModelName(getModelName(request));

        // 从响应中提取详细字段
        fillRecordFromResponse(record, response);

        chatRecordAsyncStore.saveAsync(record);
        return response;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
//        log.error("adviseStream 被调用了！");




        return streamAdvisorChain.nextStream(chatClientRequest);
    }



    private String getClientIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            return attrs.getRequest().getRemoteAddr();
        }
        return "0.0.0.0";
    }

    private String getCurrentSessionId() {
        // 可从 HttpSession 或自定义 Header 获取
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            return attrs.getRequest().getSession().getId();
        }
        return "no-session";
    }

    private String getModelName(ChatClientRequest request) {
        System.out.println("request = " + request);
        return "default-model";
    }


    /**
     * 从 ChatClientResponse 中提取 token、状态、工具等信息并填充到 record
     */
    private void fillRecordFromResponse(CustomerChatRecord record, ChatClientResponse chatClientResponse) {
        // 1. 空值保护：ChatClientResponse 或内部 ChatResponse 为空则视为异常
        if (chatClientResponse == null || chatClientResponse.chatResponse() == null) {
            record.setChatStatus(1);
            return;
        }
        ChatResponse chatResponse = chatClientResponse.chatResponse();

        // 2. 获取第一个 Generation（通常只有一个）
        List<Generation> generations = chatResponse.getResults();
        if (generations.isEmpty()) {
            record.setChatStatus(1);
            return;
        }
        Generation generation = generations.getFirst();
        AssistantMessage assistantMessage = generation.getOutput();

        // 3. 填充回答文本
        record.setAnswer(assistantMessage.getText());

        // 4. 提取 token 用量
        Usage usage = chatResponse.getMetadata().getUsage();
        record.setInputTokens((int) usage.getPromptTokens());
        record.setOutputTokens((int) usage.getCompletionTokens());

        // 5. 判断对话状态
        ChatGenerationMetadata genMeta = generation.getMetadata();
        if ("stop".equals(genMeta.getFinishReason())) {
            record.setChatStatus(0); // 正常结束
        } else {
            record.setChatStatus(1); // 非正常结束（如长度限制、拒绝回答等）
        }

        // 6. 工具调用信息（若有）
        if (!assistantMessage.getToolCalls().isEmpty()) {
            String toolNames = assistantMessage.getToolCalls().stream()
                    .map(AssistantMessage.ToolCall::name)  // ToolCall 为 Spring AI 中的类，具体包路径可能为 org.springframework.ai.model.tool.ToolCall
                    .collect(Collectors.joining(","));
            record.setToolNames(toolNames);
        }

        // 7. RAG 触发标识（可根据实际项目扩展，此处默认 0）
        record.setRagFlag(0);

        // 8. 图片地址（多模态请求时需自行从 request 中提取，这里保持 null）
        record.setImageUrl(null);
    }
}
