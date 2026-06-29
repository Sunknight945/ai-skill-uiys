package com.uiys.skillai.entity.dto;

import com.uiys.skillai.entity.CustomerChatRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerChatRecordDTO {
  private String id;

  private LocalDateTime createTime;

  private LocalDateTime updateTime;

  private Integer deleted;

  private Integer version;

  private String userId;

  private String sessionId;

  private String modelName;

  private String ask;

  private String imageUrl;

  private String answer;

  private String ip;

  private Long costTime;

  private Integer inputTokens;

  private Integer outputTokens;

  private Integer ragFlag;

  private String toolNames;

  private Integer chatStatus;

  public CustomerChatRecord toEntity() {
    CustomerChatRecord entity = new CustomerChatRecord();
    entity.setId(this.id);
    entity.setCreateTime(this.createTime);
    entity.setUpdateTime(this.updateTime);
    entity.setDeleted(this.deleted);
    entity.setVersion(this.version);
    entity.setUserId(this.userId);
    entity.setSessionId(this.sessionId);
    entity.setModelName(this.modelName);
    entity.setAsk(this.ask);
    entity.setImageUrl(this.imageUrl);
    entity.setAnswer(this.answer);
    entity.setIp(this.ip);
    entity.setCostTime(this.costTime);
    entity.setInputTokens(this.inputTokens);
    entity.setOutputTokens(this.outputTokens);
    entity.setRagFlag(this.ragFlag);
    entity.setToolNames(this.toolNames);
    entity.setChatStatus(this.chatStatus);
    return entity;
  }

  public static CustomerChatRecordDTO fromEntity(CustomerChatRecord entity) {
    CustomerChatRecordDTO dto = new CustomerChatRecordDTO();
    dto.setId(entity.getId());
    dto.setCreateTime(entity.getCreateTime());
    dto.setUpdateTime(entity.getUpdateTime());
    dto.setDeleted(entity.getDeleted());
    dto.setVersion(entity.getVersion());
    dto.setUserId(entity.getUserId());
    dto.setSessionId(entity.getSessionId());
    dto.setModelName(entity.getModelName());
    dto.setAsk(entity.getAsk());
    dto.setImageUrl(entity.getImageUrl());
    dto.setAnswer(entity.getAnswer());
    dto.setIp(entity.getIp());
    dto.setCostTime(entity.getCostTime());
    dto.setInputTokens(entity.getInputTokens());
    dto.setOutputTokens(entity.getOutputTokens());
    dto.setRagFlag(entity.getRagFlag());
    dto.setToolNames(entity.getToolNames());
    dto.setChatStatus(entity.getChatStatus());
    return dto;
  }
}
