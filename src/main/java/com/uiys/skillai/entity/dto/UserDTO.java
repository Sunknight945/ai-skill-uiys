package com.uiys.skillai.entity.dto;

import com.uiys.skillai.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
  private String id;

  private LocalDateTime createTime;

  private LocalDateTime updateTime;

  private Integer deleted;

  private Integer version;

  private String username;

  private String password;

  private String nickName;

  private String phone;

  private String email;

  private Integer status;

  private String role;

  private String aiModelName;

  private Integer dailyChatLimit;

  public User toEntity() {
    User entity = new User();
    entity.setId(this.id);
    entity.setCreateTime(this.createTime);
    entity.setUpdateTime(this.updateTime);
    entity.setDeleted(this.deleted);
    entity.setVersion(this.version);
    entity.setUsername(this.username);
    entity.setPassword(this.password);
    entity.setNickName(this.nickName);
    entity.setPhone(this.phone);
    entity.setEmail(this.email);
    entity.setStatus(this.status);
    entity.setRole(this.role);
    entity.setAiModelName(this.aiModelName);
    entity.setDailyChatLimit(this.dailyChatLimit);
    return entity;
  }

  public static UserDTO fromEntity(User entity) {
    UserDTO dto = new UserDTO();
    dto.setId(entity.getId());
    dto.setCreateTime(entity.getCreateTime());
    dto.setUpdateTime(entity.getUpdateTime());
    dto.setDeleted(entity.getDeleted());
    dto.setVersion(entity.getVersion());
    dto.setUsername(entity.getUsername());
    dto.setPassword(entity.getPassword());
    dto.setNickName(entity.getNickName());
    dto.setPhone(entity.getPhone());
    dto.setEmail(entity.getEmail());
    dto.setStatus(entity.getStatus());
    dto.setRole(entity.getRole());
    dto.setAiModelName(entity.getAiModelName());
    dto.setDailyChatLimit(entity.getDailyChatLimit());
    return dto;
  }
}
