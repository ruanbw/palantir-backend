package com.centerser.backend.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一 API 响应体
 * @param <T> 响应数据类型
 */
@Data
@Schema(description = "统一响应体")
public class ApiResult<T> {

    @Schema(description = "状态码，200表示成功", example = "200")
    private Integer code;

    @Schema(description = "响应消息", example = "操作成功")
    private String msg;

    @Schema(description = "响应数据")
    private T data;

    public ApiResult() {
    }

    public ApiResult(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(200, "success", data);
    }

    /**
     * 成功响应（带消息）
     */
    public static <T> ApiResult<T> success(String msg, T data) {
        return new ApiResult<>(200, msg, data);
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<>(200, "success", null);
    }

    /**
     * 成功响应（仅消息）
     */
    public static <T> ApiResult<T> success(String msg) {
        return new ApiResult<>(200, msg, null);
    }

    /**
     * 错误响应
     */
    public static <T> ApiResult<T> error(String msg) {
        return new ApiResult<>(500, msg, null);
    }

    /**
     * 错误响应（带状态码）
     */
    public static <T> ApiResult<T> error(Integer code, String msg) {
        return new ApiResult<>(code, msg, null);
    }

    /**
     * 空响应
     */
    public static <T> ApiResult<T> empty() {
        return new ApiResult<>(200, null, null);
    }
}
