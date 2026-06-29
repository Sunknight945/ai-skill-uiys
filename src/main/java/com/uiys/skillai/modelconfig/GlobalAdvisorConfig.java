package com.uiys.skillai.modelconfig;


import com.uiys.skillai.workplan.tool.AllTools;
import com.uiys.skillai.workplan.tool.UserOrderTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class GlobalAdvisorConfig {


    @Bean
    public ChatClientBuilderCustomizer globalAdvisorCustomizer(LogAndRecordAdvisor logAndRecordAdvisor, MessageChatMemoryAdvisor messageChatMemoryAdvisor, UserOrderTool orderTool, AllTools allTools) {
        return builder -> builder.defaultAdvisors(spec -> spec.advisors(logAndRecordAdvisor, messageChatMemoryAdvisor))
                .defaultTools(orderTool, allTools);
    }

    // 如果项目里需要直接注入 ChatClient，就定义这个 Bean
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        // 此时 builder 已经被所有 ChatClientBuilderCustomizer 处理过
        return builder.build();
    }


}
