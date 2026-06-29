package com.uiys.skillai.entity.dto;

import com.uiys.skillai.entity.UserOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserOrderDTO {
  private String id;

  private LocalDateTime createTime;

  private LocalDateTime updateTime;

  private Integer deleted;

  private Integer version;

  private String orderId;

  private String userName;

  private String phone;

  private String plan;

  private Double price;

  private String status;

  public UserOrder toEntity() {
    UserOrder entity = new UserOrder();
    entity.setId(this.id);
    entity.setCreateTime(this.createTime);
    entity.setUpdateTime(this.updateTime);
    entity.setDeleted(this.deleted);
    entity.setVersion(this.version);
    entity.setOrderId(this.orderId);
    entity.setUserName(this.userName);
    entity.setPhone(this.phone);
    entity.setPlan(this.plan);
    entity.setPrice(this.price);
    entity.setStatus(this.status);
    return entity;
  }

  public static UserOrderDTO fromEntity(UserOrder entity) {
    UserOrderDTO dto = new UserOrderDTO();
    dto.setId(entity.getId());
    dto.setCreateTime(entity.getCreateTime());
    dto.setUpdateTime(entity.getUpdateTime());
    dto.setDeleted(entity.getDeleted());
    dto.setVersion(entity.getVersion());
    dto.setOrderId(entity.getOrderId());
    dto.setUserName(entity.getUserName());
    dto.setPhone(entity.getPhone());
    dto.setPlan(entity.getPlan());
    dto.setPrice(entity.getPrice());
    dto.setStatus(entity.getStatus());
    return dto;
  }
}
