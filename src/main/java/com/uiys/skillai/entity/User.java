package com.uiys.skillai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import uiys.data.base.BaseEntity;

@Data
@Entity
@Table
@TableName("user")
@EqualsAndHashCode(callSuper = true)
//@GenFromEntity(feignGen = false, serviceGen = true, mapperGen = false, mapperXmlGen = false, controllerGen = false)
public class User extends BaseEntity {


    /**
     * 登录账号，唯一
     */
    @TableField("username")
    private String username;

    /**
     * 登录密码（加密存储，BCrypt）
     */
    @TableField("password")
    private String password;

    /**
     * 用户昵称
     */
    @TableField("nick_name")
    private String nickName;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 用户状态：0-禁用 1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 用户角色：admin管理员 / user普通用户
     * admin：可查看全部对话、模型配置
     * user：仅自有对话机器人会话
     */
    @TableField("role")
    private String role;

    /**
     * 当前用户可用AI模型名称（ollama模型，如 qwen2.5:7b）
     */
    @TableField("ai_model_name")
    private String aiModelName;

    /**
     * 用户每日AI对话次数限额
     */
    @TableField("daily_chat_limit")
    private Integer dailyChatLimit;


}