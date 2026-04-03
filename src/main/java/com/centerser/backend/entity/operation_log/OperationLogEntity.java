package com.centerser.backend.entity.operation_log;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 
 */
@Data
@TableName("t_operation_log")
public class OperationLogEntity {
    private Long id;
    private Long userId; // 操作用户
    private String username; // 用户名
    private String module; // 操作模块
    private String type; // 操作类型
    private String description; // 描述
    private String params; // 请求参数（JSON）
    private String result; // 返回结果（可选）
    private Long duration; // 执行时长(ms)
    private String ip; // 客户端IP
    private String userAgent; // 浏览器信息
    private String requestUri; // 请求路径
    private String method; // 请求方式
    private Integer status; // 状态（0失败 1成功）
    private String errorMsg; // 错误信息
    private LocalDateTime createTime;
}
