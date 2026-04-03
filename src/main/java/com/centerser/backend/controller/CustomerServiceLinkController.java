package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.CustomerServiceLinkConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.customer_service_link.CustomerServiceLink;
import com.centerser.backend.entity.customer_service_link.dto.SaveCustomerServiceLinkDto;
import com.centerser.backend.entity.customer_service_link.dto.UpdateCustomerServiceLinkDto;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkDetailVo;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkPageVo;
import com.centerser.backend.service.CustomerServiceLinkService;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客服链接 Controller
 */
@RestController
@RequestMapping("/customer-service-links")
@Tag(name = "客服链接管理", description = "客服链接CRUD相关接口")
public class CustomerServiceLinkController {

    private final CustomerServiceLinkService customerServiceLinkService;

    public CustomerServiceLinkController(CustomerServiceLinkService customerServiceLinkService) {
        this.customerServiceLinkService = customerServiceLinkService;
    }

    @PostMapping
    @Operation(summary = "创建客服链接", description = "创建新客服链接")
    @OperationLogAnnotation(module = "客服链接管理", type = "CREATE", description = "创建新客服链接")
    public ApiResult<CustomerServiceLinkDetailVo> create(@Valid @RequestBody SaveCustomerServiceLinkDto dto) {
        CustomerServiceLink entity = CustomerServiceLinkConverter.INSTANCE.toEntity(dto);
        CustomerServiceLink created = customerServiceLinkService.createLink(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", CustomerServiceLinkConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取客服链接详情", description = "根据ID获取客服链接详情")
    @OperationLogAnnotation(module = "客服链接管理", type = "QUERY", description = "根据ID获取客服链接详情")
    public ApiResult<CustomerServiceLinkDetailVo> getById(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id) {
        CustomerServiceLink entity = customerServiceLinkService.getById(id);
        if (entity == null) {
            return ApiResult.error("客服链接不存在");
        }
        return ApiResult.success(CustomerServiceLinkConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询客服链接列表", description = "分页查询（支持按类型精确、链接地址模糊筛选）")
    @OperationLogAnnotation(module = "客服链接管理", type = "QUERY", description = "分页查询客服链接列表")
    public ApiResult<Page<CustomerServiceLinkPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "类型（telegram/x/watch，精确匹配）") @RequestParam(name = "type", required = false) String type,
            @Schema(description = "客服链接地址（模糊）") @RequestParam(name = "url", required = false) String url) {
        Page<CustomerServiceLinkPageVo> pageVo = customerServiceLinkService.pageLinks(current, size, type, url);
        return ApiResult.success(pageVo);
    }

    @SaIgnore
    @GetMapping("/all")
    @Operation(summary = "查询全部客服链接（无需登录）", description = "查询全部客服链接列表（不校验登录状态）")
    public ApiResult<List<CustomerServiceLinkDetailVo>> listAll() {
        List<CustomerServiceLink> list = customerServiceLinkService.listAllLinks();
        return ApiResult.success(CustomerServiceLinkConverter.INSTANCE.toDetailVoList(list));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新客服链接", description = "更新客服链接信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "客服链接管理", type = "UPDATE", description = "更新客服链接信息")
    public ApiResult<CustomerServiceLinkDetailVo> update(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateCustomerServiceLinkDto dto) {
        dto.setId(id);
        CustomerServiceLink existing = customerServiceLinkService.getById(id);
        if (existing == null) {
            return ApiResult.error("客服链接不存在");
        }
        CustomerServiceLink entity = CustomerServiceLinkConverter.INSTANCE.toEntity(dto);
        entity.setId(id);
        if (!customerServiceLinkService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        CustomerServiceLink updated = customerServiceLinkService.getById(id);
        return ApiResult.success("更新成功", CustomerServiceLinkConverter.INSTANCE.toDetailVo(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除客服链接", description = "根据ID删除客服链接")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "客服链接管理", type = "DELETE", description = "根据ID删除客服链接")
    public ApiResult<Void> delete(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id) {
        CustomerServiceLink existing = customerServiceLinkService.getById(id);
        if (existing == null) {
            return ApiResult.error("客服链接不存在");
        }
        if (!customerServiceLinkService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}
