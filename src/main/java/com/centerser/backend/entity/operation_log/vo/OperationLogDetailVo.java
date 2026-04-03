package com.centerser.backend.entity.operation_log.vo;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 操作日志详情响应VO
 *
 * @author rbw
 * @since 2026-01-30
 */
@Data
@Schema(description = "操作日志详情响应VO")
public class OperationLogDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "操作用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "操作模块")
    private String module;

    @Schema(description = "操作类型")
    private String type;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "请求参数（JSON）")
    private String params;

    @Schema(description = "返回结果")
    private String result;

    @Schema(description = "执行时长(ms)")
    private Long duration;

    @Schema(description = "客户端IP")
    private String ip;

    @Schema(description = "浏览器信息")
    private String userAgent;

    @Schema(description = "请求路径")
    private String requestUri;

    @Schema(description = "请求方式")
    private String method;

    @Schema(description = "状态（0失败 1成功）")
    private Integer status;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
