package com.uiys.skillai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chat_memory")
public class ChatMemoryEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("conversation_id")
    private String conversationId;

    @TableField("message_type")
    private String messageType;

    @TableField("content")
    private String content;

    @TableField("metadata_json")
    private String metadataJson;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}