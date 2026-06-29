package com.uiys.skillai.entity.vo;

import com.uiys.skillai.entity.User;
import com.uiys.skillai.entity.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {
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

  public static UserVO fromEntity(User entity) {
    UserVO vo = new UserVO();
    vo.setId(entity.getId());
    vo.setCreateTime(entity.getCreateTime());
    vo.setUpdateTime(entity.getUpdateTime());
    vo.setDeleted(entity.getDeleted());
    vo.setVersion(entity.getVersion());
    vo.setUsername(entity.getUsername());
    vo.setPassword(entity.getPassword());
    vo.setNickName(entity.getNickName());
    vo.setPhone(entity.getPhone());
    vo.setEmail(entity.getEmail());
    vo.setStatus(entity.getStatus());
    vo.setRole(entity.getRole());
    vo.setAiModelName(entity.getAiModelName());
    vo.setDailyChatLimit(entity.getDailyChatLimit());
    return vo;
  }

  public UserDTO toDTO() {
    UserDTO dto = new UserDTO();
    dto.setId(this.id);
    dto.setCreateTime(this.createTime);
    dto.setUpdateTime(this.updateTime);
    dto.setDeleted(this.deleted);
    dto.setVersion(this.version);
    dto.setUsername(this.username);
    dto.setPassword(this.password);
    dto.setNickName(this.nickName);
    dto.setPhone(this.phone);
    dto.setEmail(this.email);
    dto.setStatus(this.status);
    dto.setRole(this.role);
    dto.setAiModelName(this.aiModelName);
    dto.setDailyChatLimit(this.dailyChatLimit);
    return dto;
  }
}
