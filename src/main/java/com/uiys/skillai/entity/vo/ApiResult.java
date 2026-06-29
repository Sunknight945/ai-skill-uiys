package com.uiys.skillai.entity.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 统一API响应结果封装
 *
 * @param <T> 数据类型
 */
@Data
@Accessors(chain = true)  // 支持链式调用
@JsonInclude(JsonInclude.Include.NON_NULL)  // null值不序列化
public class ApiResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：0-成功，非0-失败
     */
    private int code;

    /**
     * 状态信息
     */
    private String msg;

    /**
     * 会话ID
     */
    private String conversationId;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 默认私有构造，强制使用工厂方法
     */
    private ApiResult() {
        this.timestamp = System.currentTimeMillis();
    }

    // ============ 成功响应 ============

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<T>()
                .setCode(0)
                .setMsg("success");
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<T>()
                .setCode(0)
                .setMsg("success")
                .setData(data);
    }

    /**
     * 成功响应（带数据 + 会话ID）
     */
    public static <T> ApiResult<T> success(String conversationId, T data) {
        return new ApiResult<T>()
                .setCode(0)
                .setMsg("success")
                .setConversationId(conversationId)
                .setData(data);
    }

    // ============ 错误响应 ============

    /**
     * 错误响应（自定义错误信息）
     */
    public static <T> ApiResult<T> error(String msg) {
        return new ApiResult<T>()
                .setCode(-1)
                .setMsg(msg);
    }

    /**
     * 错误响应（自定义错误码 + 错误信息）
     */
    public static <T> ApiResult<T> error(int code, String msg) {
        return new ApiResult<T>()
                .setCode(code)
                .setMsg(msg);
    }

    /**
     * 错误响应（带会话ID）
     */
    public static <T> ApiResult<T> error(String conversationId, int code, String msg) {
        return new ApiResult<T>()
                .setCode(code)
                .setMsg(msg)
                .setConversationId(conversationId);
    }

    // ============ 常用错误码快捷方法 ============

    /**
     * 参数错误
     */
    public static <T> ApiResult<T> badRequest(String msg) {
        return error(400, msg);
    }

    /**
     * 未授权
     */
    public static <T> ApiResult<T> unauthorized(String msg) {
        return error(401, msg);
    }

    /**
     * 禁止访问
     */
    public static <T> ApiResult<T> forbidden(String msg) {
        return error(403, msg);
    }

    /**
     * 资源不存在
     */
    public static <T> ApiResult<T> notFound(String msg) {
        return error(404, msg);
    }

    /**
     * 服务器内部错误
     */
    public static <T> ApiResult<T> internalError(String msg) {
        return error(500, msg);
    }

    // ============ 判断方法 ============

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code == 0;
    }

    /**
     * 判断是否失败
     */
    public boolean isError() {
        return this.code != 0;
    }

    // ============ 链式调用支持 ============

    // 由于使用了 @Accessors(chain = true)，setter方法会返回this
    // 不需要额外写with方法
}