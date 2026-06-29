package com.uiys.skillai.entity.vo;

import com.uiys.skillai.entity.CustomerChatRecord;
import com.uiys.skillai.entity.dto.CustomerChatRecordDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerChatRecordVO {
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

  public static CustomerChatRecordVO fromEntity(CustomerChatRecord entity) {
    CustomerChatRecordVO vo = new CustomerChatRecordVO();
    vo.setId(entity.getId());
    vo.setCreateTime(entity.getCreateTime());
    vo.setUpdateTime(entity.getUpdateTime());
    vo.setDeleted(entity.getDeleted());
    vo.setVersion(entity.getVersion());
    vo.setUserId(entity.getUserId());
    vo.setSessionId(entity.getSessionId());
    vo.setModelName(entity.getModelName());
    vo.setAsk(entity.getAsk());
    vo.setImageUrl(entity.getImageUrl());
    vo.setAnswer(entity.getAnswer());
    vo.setIp(entity.getIp());
    vo.setCostTime(entity.getCostTime());
    vo.setInputTokens(entity.getInputTokens());
    vo.setOutputTokens(entity.getOutputTokens());
    vo.setRagFlag(entity.getRagFlag());
    vo.setToolNames(entity.getToolNames());
    vo.setChatStatus(entity.getChatStatus());
    return vo;
  }

  public CustomerChatRecordDTO toDTO() {
    CustomerChatRecordDTO dto = new CustomerChatRecordDTO();
    dto.setId(this.id);
    dto.setCreateTime(this.createTime);
    dto.setUpdateTime(this.updateTime);
    dto.setDeleted(this.deleted);
    dto.setVersion(this.version);
    dto.setUserId(this.userId);
    dto.setSessionId(this.sessionId);
    dto.setModelName(this.modelName);
    dto.setAsk(this.ask);
    dto.setImageUrl(this.imageUrl);
    dto.setAnswer(this.answer);
    dto.setIp(this.ip);
    dto.setCostTime(this.costTime);
    dto.setInputTokens(this.inputTokens);
    dto.setOutputTokens(this.outputTokens);
    dto.setRagFlag(this.ragFlag);
    dto.setToolNames(this.toolNames);
    dto.setChatStatus(this.chatStatus);
    return dto;
  }
}
