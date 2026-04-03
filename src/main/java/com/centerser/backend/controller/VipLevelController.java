package com.centerser.backend.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.VipLevelConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.viplevel.VipLevel;
import com.centerser.backend.entity.viplevel.dto.SaveVipLevelDto;
import com.centerser.backend.entity.viplevel.dto.UpdateVipLevelDto;
import com.centerser.backend.entity.viplevel.vo.VipLevelDetailVo;
import com.centerser.backend.entity.viplevel.vo.VipLevelPageVo;
import com.centerser.backend.service.VipLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * VIP等级Controller
 */
@RestController
@RequestMapping("/vip-levels")
@Tag(name = "VIP等级管理", description = "VIP等级CRUD相关接口")
public class VipLevelController {

    private final VipLevelService vipLevelService;

    public VipLevelController(VipLevelService vipLevelService) {
        this.vipLevelService = vipLevelService;
    }

    @PostMapping
    @Operation(summary = "创建VIP等级", description = "创建新VIP等级")
    @OperationLogAnnotation(module = "VIP等级管理", type = "CREATE", description = "创建新VIP等级")
    public ApiResult<VipLevelDetailVo> create(@Valid @RequestBody SaveVipLevelDto dto) {
        VipLevel entity = VipLevelConverter.INSTANCE.toVipLevel(dto);
        VipLevel created = vipLevelService.createVipLevel(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", VipLevelConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取VIP等级详情", description = "根据ID获取VIP等级详情")
    @OperationLogAnnotation(module = "VIP等级管理", type = "QUERY", description = "根据ID获取VIP等级详情")
    public ApiResult<VipLevelDetailVo> getById(
            @Schema(description = "VIP等级ID", example = "1") @PathVariable("id") Long id) {
        VipLevel entity = vipLevelService.getById(id);
        if (entity == null) {
            return ApiResult.error("VIP等级不存在");
        }
        return ApiResult.success(VipLevelConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询VIP等级列表", description = "分页查询VIP等级列表")
    @OperationLogAnnotation(module = "VIP等级管理", type = "QUERY", description = "分页查询VIP等级列表")
    public ApiResult<Page<VipLevelPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "VIP等级标签（模糊）") @RequestParam(name = "levelLabel", required = false) String levelLabel,
            @Schema(description = "备注（模糊）") @RequestParam(name = "remark", required = false) String remark) {
        Page<VipLevelPageVo> pageVo = vipLevelService.pageVipLevels(current, size, levelLabel, remark);
        return ApiResult.success(pageVo);
    }

    @SaIgnore
    @GetMapping("/all")
    @Operation(summary = "查询所有VIP等级", description = "查询所有VIP等级（用于前台渲染/展示）")
    @OperationLogAnnotation(module = "VIP等级管理", type = "QUERY", description = "查询所有VIP等级")
    public ApiResult<List<VipLevelDetailVo>> all() {
        List<VipLevel> list = vipLevelService.lambdaQuery()
                .orderByAsc(VipLevel::getId)
                .list();
        return ApiResult.success(VipLevelConverter.INSTANCE.toDetailVoList(list));
    }

    @GetMapping("/options")
    @Operation(summary = "获取VIP等级选项列表", description = "获取所有VIP等级并返回下拉选项（label/value）")
    @OperationLogAnnotation(module = "VIP等级管理", type = "QUERY", description = "获取VIP等级选项列表")
    public ApiResult<List<OptionVo>> options() {
        List<OptionVo> list = vipLevelService.listOptions();
        return ApiResult.success(list);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新VIP等级", description = "更新VIP等级信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "VIP等级管理", type = "UPDATE", description = "更新VIP等级信息")
    public ApiResult<VipLevelDetailVo> update(
            @Schema(description = "VIP等级ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateVipLevelDto dto) {
        dto.setId(id);
        VipLevel existing = vipLevelService.getById(id);
        if (existing == null) {
            return ApiResult.error("VIP等级不存在");
        }

        VipLevel entity = VipLevelConverter.INSTANCE.toVipLevel(dto);
        entity.setId(id);
        if (!vipLevelService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        VipLevel updated = vipLevelService.getById(id);
        return ApiResult.success("更新成功", VipLevelConverter.INSTANCE.toDetailVo(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除VIP等级", description = "根据ID删除VIP等级")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "VIP等级管理", type = "DELETE", description = "根据ID删除VIP等级")
    public ApiResult<Void> delete(
            @Schema(description = "VIP等级ID", example = "1") @PathVariable("id") Long id) {
        VipLevel existing = vipLevelService.getById(id);
        if (existing == null) {
            return ApiResult.error("VIP等级不存在");
        }
        if (!vipLevelService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}

