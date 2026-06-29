package com.uiys.skillai.entity.vo;

import com.uiys.skillai.entity.UserOrder;
import com.uiys.skillai.entity.dto.UserOrderDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserOrderVO {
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

  public static UserOrderVO fromEntity(UserOrder entity) {
    UserOrderVO vo = new UserOrderVO();
    vo.setId(entity.getId());
    vo.setCreateTime(entity.getCreateTime());
    vo.setUpdateTime(entity.getUpdateTime());
    vo.setDeleted(entity.getDeleted());
    vo.setVersion(entity.getVersion());
    vo.setOrderId(entity.getOrderId());
    vo.setUserName(entity.getUserName());
    vo.setPhone(entity.getPhone());
    vo.setPlan(entity.getPlan());
    vo.setPrice(entity.getPrice());
    vo.setStatus(entity.getStatus());
    return vo;
  }

  public UserOrderDTO toDTO() {
    UserOrderDTO dto = new UserOrderDTO();
    dto.setId(this.id);
    dto.setCreateTime(this.createTime);
    dto.setUpdateTime(this.updateTime);
    dto.setDeleted(this.deleted);
    dto.setVersion(this.version);
    dto.setOrderId(this.orderId);
    dto.setUserName(this.userName);
    dto.setPhone(this.phone);
    dto.setPlan(this.plan);
    dto.setPrice(this.price);
    dto.setStatus(this.status);
    return dto;
  }
}
