package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.DictValueConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dictvalue.DictValue;
import com.centerser.backend.entity.dictvalue.dto.SaveDictValueDto;
import com.centerser.backend.entity.dictvalue.dto.UpdateDictValueDto;
import com.centerser.backend.entity.dictvalue.vo.DictOptionVo;
import com.centerser.backend.entity.dictvalue.vo.DictValueDetailVo;
import com.centerser.backend.entity.dictvalue.vo.DictValuePageVo;
import com.centerser.backend.service.DictValueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典项Controller
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/dict-values")
@Tag(name = "字典项管理", description = "字典项CRUD及按 dictCode 查询选项接口")
public class DictValueController {

    private final DictValueService dictValueService;

    public DictValueController(DictValueService dictValueService) {
        this.dictValueService = dictValueService;
    }

    @PostMapping
    @Operation(summary = "创建字典项", description = "创建新字典项")
    @OperationLogAnnotation(module = "字典项管理", type = "CREATE", description = "创建新字典项")
    public ApiResult<DictValueDetailVo> create(@Valid @RequestBody SaveDictValueDto dto) {
        DictValue entity = DictValueConverter.INSTANCE.toDictValue(dto);
        DictValue created = dictValueService.createDictValue(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", DictValueConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/options")
    @Operation(summary = "按字典编码获取选项列表", description = "根据 dictCode 查询字典项，返回下拉选项（label/value）")
    @OperationLogAnnotation(module = "字典项管理", type = "QUERY", description = "根据 dictCode 查询字典项，返回下拉选项（label/value）")
    public ApiResult<List<DictOptionVo>> options(
            @Schema(description = "字典编码", example = "config_type", requiredMode = Schema.RequiredMode.REQUIRED)
            @RequestParam("dictCode") String dictCode) {
        List<DictOptionVo> list = dictValueService.listOptionsByDictCode(dictCode);
        return ApiResult.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取字典项详情", description = "根据ID获取字典项详情")
    @OperationLogAnnotation(module = "字典项管理", type = "QUERY", description = "根据ID获取字典项详情")
    public ApiResult<DictValueDetailVo> getById(
            @Schema(description = "字典项ID", example = "1") @PathVariable("id") Long id) {
        DictValue entity = dictValueService.getById(id);
        if (entity == null) {
            return ApiResult.error("字典项不存在");
        }
        return ApiResult.success(DictValueConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询字典项列表", description = "分页查询字典项列表，支持 dictId、dictCode 等筛选")
    @OperationLogAnnotation(module = "字典项管理", type = "QUERY", description = "分页查询字典项列表，支持 dictId、dictCode 等筛选")
    public ApiResult<Page<DictValuePageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "字典类型ID") @RequestParam(name = "dictId", required = false) Long dictId,
            @Schema(description = "字典编码（用于筛选）") @RequestParam(name = "dictCode", required = false) String dictCode,
            @Schema(description = "显示名称") @RequestParam(name = "dictLabel", required = false) String dictLabel,
            @Schema(description = "存储值") @RequestParam(name = "dictValue", required = false) String dictValue,
            @Schema(description = "备注") @RequestParam(name = "remark", required = false) String remark) {
        Page<DictValuePageVo> pageVo = dictValueService.pageDictValue(current, size, dictId, dictCode, dictLabel, dictValue, remark);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新字典项", description = "更新字典项信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "字典项管理", type = "UPDATE", description = "更新字典项信息")
    public ApiResult<DictValueDetailVo> update(
            @Schema(description = "字典项ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateDictValueDto dto) {
        dto.setId(id);
        DictValue existing = dictValueService.getById(id);
        if (existing == null) {
            return ApiResult.error("字典项不存在");
        }
        DictValue entity = DictValueConverter.INSTANCE.toDictValue(dto);
        entity.setId(id);
        if (!dictValueService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        return ApiResult.success("更新成功", DictValueConverter.INSTANCE.toDetailVo(entity));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除字典项", description = "根据ID删除字典项")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "字典项管理", type = "DELETE", description = "根据ID删除字典项")
    public ApiResult<Void> delete(
            @Schema(description = "字典项ID", example = "1") @PathVariable("id") Long id) {
        DictValue existing = dictValueService.getById(id);
        if (existing == null) {
            return ApiResult.error("字典项不存在");
        }
        if (!dictValueService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}
