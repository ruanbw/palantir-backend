package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.DictConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dict.Dict;
import com.centerser.backend.entity.dict.dto.SaveDictDto;
import com.centerser.backend.entity.dict.dto.UpdateDictDto;
import com.centerser.backend.entity.dict.vo.DictDetailVo;
import com.centerser.backend.entity.dict.vo.DictPageVo;
import com.centerser.backend.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * 字典类型Controller
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/dicts")
@Tag(name = "字典类型管理", description = "字典类型CRUD相关接口")
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @PostMapping
    @Operation(summary = "创建字典类型", description = "创建新字典类型，dictCode 唯一")
    @OperationLogAnnotation(module = "字典类型管理", type = "CREATE", description = "创建新字典类型，dictCode 唯一")
    public ApiResult<DictDetailVo> create(@Valid @RequestBody SaveDictDto dto) {
        Dict dict = DictConverter.INSTANCE.toDict(dto);
        Dict created = dictService.createDict(dict);
        if (created == null) {
            return ApiResult.error("创建失败，编码已存在");
        }
        return ApiResult.success("创建成功", DictConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取字典类型详情", description = "根据ID获取字典类型详情")
    @OperationLogAnnotation(module = "字典类型管理", type = "QUERY", description = "根据ID获取字典类型详情")
    public ApiResult<DictDetailVo> getById(
            @Schema(description = "字典类型ID", example = "1") @PathVariable("id") Long id) {
        Dict dict = dictService.getById(id);
        if (dict == null) {
            return ApiResult.error("字典类型不存在");
        }
        return ApiResult.success(DictConverter.INSTANCE.toDetailVo(dict));
    }

    @GetMapping
    @Operation(summary = "分页查询字典类型列表", description = "分页查询字典类型列表")
    @OperationLogAnnotation(module = "字典类型管理", type = "QUERY", description = "分页查询字典类型列表")
    public ApiResult<Page<DictPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "字典编码") @RequestParam(name = "dictCode", required = false) String dictCode,
            @Schema(description = "备注") @RequestParam(name = "remark", required = false) String remark) {
        Page<DictPageVo> pageVo = dictService.pageDict(current, size, dictCode, remark);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新字典类型", description = "更新字典类型信息；若修改 dictCode 则校验唯一")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "字典类型管理", type = "UPDATE", description = "更新字典类型信息；若修改 dictCode 则校验唯一")
    public ApiResult<DictDetailVo> update(
            @Schema(description = "字典类型ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateDictDto dto) {
        dto.setId(id);
        Dict existing = dictService.getById(id);
        if (existing == null) {
            return ApiResult.error("字典类型不存在");
        }
        if (dto.getDictCode() != null && !dto.getDictCode().equals(existing.getDictCode())
                && dictService.isDictCodeOccupiedByOther(id, dto.getDictCode())) {
            return ApiResult.error("字典编码已被占用");
        }
        Dict dict = DictConverter.INSTANCE.toDict(dto);
        dict.setId(id);
        if (!dictService.updateById(dict)) {
            return ApiResult.error("更新失败");
        }
        return ApiResult.success("更新成功", DictConverter.INSTANCE.toDetailVo(dict));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除字典类型", description = "根据ID删除字典类型（关联字典项级联删除）")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "字典类型管理", type = "DELETE", description = "根据ID删除字典类型（关联字典项级联删除）")
    public ApiResult<Void> delete(
            @Schema(description = "字典类型ID", example = "1") @PathVariable("id") Long id) {
        Dict existing = dictService.getById(id);
        if (existing == null) {
            return ApiResult.error("字典类型不存在");
        }
        if (!dictService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}
