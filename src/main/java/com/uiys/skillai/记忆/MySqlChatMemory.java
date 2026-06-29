package com.uiys.skillai.记忆;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.uiys.skillai.entity.ChatMemoryEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class MySqlChatMemory implements ChatMemory {

    private final ChatMemoryMapper mapper;

    @Override
    public void add(String conversationId, Message message) {
        ChatMemoryEntity entity = new ChatMemoryEntity();
        entity.setConversationId(conversationId);
        entity.setMessageType(determineMessageType(message));
        entity.setContent(message.getText());
        entity.setMetadataJson("{}");
        entity.setCreatedAt(LocalDateTime.now());
        mapper.insert(entity);
        log.info("记忆已保存: conversationId={}, type={}", conversationId, entity.getMessageType());
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        for (Message message : messages) {
            // 复用你已有的单条保存逻辑
            add(conversationId, message);
        }

        log.info("批量记忆已保存: conversationId={}, 消息数={}", conversationId, messages.size());
    }

    @Override
    public List<Message> get(String conversationId) {
        List<ChatMemoryEntity> entities;
        if (16 <= 0) {
            entities = mapper.findByConversationId(conversationId);
        } else {
            // 先倒序取 lastN 条，再反转恢复时间顺序
            List<ChatMemoryEntity> lastNEntities = mapper.findLastNByConversationId(conversationId, 16);
            Collections.reverse(lastNEntities);
            entities = lastNEntities;
        }

        List<Message> messages = new ArrayList<>();
        for (ChatMemoryEntity entity : entities) {
            messages.add(toSpringAiMessage(entity));
        }
        log.info("记忆已加载: conversationId={}, 消息数={}", conversationId, messages.size());
        return messages;
    }



    @Override
    public void clear(String conversationId) {
        QueryWrapper<ChatMemoryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("conversation_id", conversationId);
        mapper.delete(queryWrapper);
        log.debug("记忆已清除: conversationId={}", conversationId);
    }

    private String determineMessageType(Message message) {
        if (message instanceof UserMessage) {
            return "user";
        } else if (message instanceof AssistantMessage) {
            return "assistant";
        } else if (message instanceof SystemMessage) {
            return "system";
        }
        return "unknown";
    }

    private Message toSpringAiMessage(ChatMemoryEntity entity) {
        if (entity == null || entity.getMessageType() == null) {
            return new UserMessage("");
        }

        String content = entity.getContent() != null ? entity.getContent() : "";
        return switch (entity.getMessageType().toLowerCase()) {
            case "assistant" -> new AssistantMessage(content);
            case "system"    -> new SystemMessage(content);
            default          -> new UserMessage(content);
        };
    }
}