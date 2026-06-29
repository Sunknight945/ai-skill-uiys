package com.uiys.skillai.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import uiys.data.base.BaseEntity;

@Data
@Entity
@Table(name = "customer_chat_record")
@TableName("customer_chat_record")
@Schema(description = "用户对话记录表")
@EqualsAndHashCode(callSuper = true)
//@GenFromEntity(feignGen = false, serviceGen = false, mapperGen = false, mapperXmlGen = false, controllerGen = false,voGen = false,dtoGen = false)
public class CustomerChatRecord extends BaseEntity {

    @Schema(description = "用户唯一标识，关联sys_user.id")
    @TableField("user_id")
    private String userId;

    @Schema(description = "会话ID，同一轮多轮对话共用一个sessionId")
    @TableField("session_id")
    private String sessionId;

    @Schema(description = "使用的大模型名称，如 qwen2.5:7b / llava:7b")
    @TableField("model_name")
    private String modelName;

    @Schema(description = "用户提问内容")
    @TableField("ask")
    private String ask;

    @Schema(description = "提问附带图片地址(多模态llava模型使用，无图为空)")
    @TableField("image_url")
    private String imageUrl;

    @Schema(description = "AI回复内容")
    @TableField("answer")
    private String answer;

    @Schema(description = "客户端请求IP")
    @TableField("ip")
    private String ip;

    @Schema(description = "接口耗时 单位ms")
    @TableField("cost_time")
    private Long costTime;

    @Schema(description = "输入消耗token")
    @TableField("input_tokens")
    private Integer inputTokens;

    @Schema(description = "输出消耗token")
    @TableField("output_tokens")
    private Integer outputTokens;

    @Schema(description = "是否触发RAG检索 0否 1是")
    @TableField("rag_flag")
    private Integer ragFlag;

    @Schema(description = "调用的工具名称，多个逗号分隔（如getWeather、queryOrder、searchNetInfo）")
    @TableField("tool_names")
    private String toolNames;

    @Schema(description = "对话状态：0正常 1模型异常 2工具调用失败")
    @TableField("chat_status")
    private Integer chatStatus;

}
