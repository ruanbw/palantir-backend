package com.centerser.backend.controller;

import java.time.LocalDateTime;

import com.centerser.backend.converter.OperationLogConverter;
import com.centerser.backend.entity.operation_log.OperationLogEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.operation_log.vo.OperationLogDetailVo;
import com.centerser.backend.entity.operation_log.vo.OperationLogPageVo;
import com.centerser.backend.service.OperationLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 操作日志Controller
 *
 * @author rbw
 * @since 2026-01-30
 */
@RestController
@RequestMapping("/operation-logs")
@Tag(name = "操作日志", description = "操作日志查询接口")
public class OperationLogController {

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取操作日志详情", description = "根据ID获取操作日志详情")
    public ApiResult<OperationLogDetailVo> getById(
            @Schema(description = "操作日志ID", example = "1") @PathVariable("id") Long id) {
        OperationLogEntity log = operationLogService.getById(id);
        if (log == null) {
            return ApiResult.error("操作日志不存在");
        }
        OperationLogDetailVo vo = OperationLogConverter.INSTANCE.toDetailVo(log);
        return ApiResult.success(vo);
    }

    @GetMapping
    @Operation(summary = "分页查询操作日志", description = "分页查询操作日志，支持按模块、类型、用户名、状态、时间范围筛选")
    public ApiResult<Page<OperationLogPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "操作模块") @RequestParam(name = "module", required = false) String module,
            @Schema(description = "操作类型") @RequestParam(name = "type", required = false) String type,
            @Schema(description = "用户名") @RequestParam(name = "username", required = false) String username,
            @Schema(description = "状态（0失败 1成功）") @RequestParam(name = "status", required = false) Integer status,
            @Schema(description = "开始时间", example = "2026-01-01T00:00:00") @RequestParam(name = "startTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Schema(description = "结束时间", example = "2026-01-31T23:59:59") @RequestParam(name = "endTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Page<OperationLogPageVo> pageVo = operationLogService.page(current, size, module, type, username, status, startTime, endTime);
        return ApiResult.success(pageVo);
    }
}
