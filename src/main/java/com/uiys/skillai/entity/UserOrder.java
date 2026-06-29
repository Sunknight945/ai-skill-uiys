package com.uiys.skillai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import uiys.data.base.BaseEntity;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_order")
@TableName("user_order")
@Schema(description = "用户订单表")
@EqualsAndHashCode(callSuper = true)
//@GenFromEntity(feignGen = false, serviceGen = false, mapperGen = false, mapperXmlGen = false, controllerGen = false)
public class UserOrder extends BaseEntity {
    String orderId;
    String userName;
    String phone;
    String plan;       // SWIMMING / BBQ / RIDER / COMBO
    Double price;
    String status;     // PAID / CANCELLED / COMPLETED
    LocalDateTime createTime;
}