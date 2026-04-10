package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.public_config.PublicConfig;
import com.centerser.backend.service.PublicConfigService;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公共配置（MySQL）
 *
 * @author rbw
 * @since 2026-03-27
 */
@RestController
@RequestMapping("/public-config")
@Tag(name = "公共配置", description = "公共配置 MySQL 读写")
public class PublicConfigController {

    private final PublicConfigService publicConfigService;

    public PublicConfigController(PublicConfigService publicConfigService) {
        this.publicConfigService = publicConfigService;
    }

    @SaIgnore
    @GetMapping
    @Operation(summary = "获取公共配置", description = "从 MySQL 读取公共配置，无数据时返回空对象（无需登录）")
    @OperationLogAnnotation(module = "公共配置", type = "QUERY", description = "从 MySQL 获取公共配置")
    public ApiResult<PublicConfig> get() {
        return ApiResult.success(publicConfigService.get());
    }

    @PutMapping
    @Operation(summary = "保存公共配置", description = "将公共配置写入 MySQL")
    @OperationLogAnnotation(module = "公共配置", type = "UPDATE", description = "保存公共配置到 MySQL")
    public ApiResult<Void> save(@RequestBody PublicConfig body) {
        publicConfigService.save(body);
        return ApiResult.success("保存成功");
    }
}
