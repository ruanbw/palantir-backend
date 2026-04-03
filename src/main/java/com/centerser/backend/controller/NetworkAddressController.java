package com.centerser.backend.controller;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.NetworkAddressConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.entity.network_address.dto.SaveNetworkAddressDto;
import com.centerser.backend.entity.network_address.dto.UpdateNetworkAddressDto;
import com.centerser.backend.entity.network_address.vo.NetworkAddressDetailVo;
import com.centerser.backend.entity.network_address.vo.NetworkAddressPageVo;
import com.centerser.backend.service.NetworkAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * 网络地址Controller
 */
@RestController
@RequestMapping("/network-addresses")
@Tag(name = "网络地址管理", description = "网络地址CRUD相关接口")
public class NetworkAddressController {

    private final NetworkAddressService networkAddressService;

    public NetworkAddressController(NetworkAddressService networkAddressService) {
        this.networkAddressService = networkAddressService;
    }

    @PostMapping
    @Operation(summary = "创建网络地址", description = "创建新网络地址")
    @OperationLogAnnotation(module = "网络地址管理", type = "CREATE", description = "创建新网络地址")
    public ApiResult<NetworkAddressDetailVo> create(@Valid @RequestBody SaveNetworkAddressDto dto) {
        NetworkAddress entity = NetworkAddressConverter.INSTANCE.toEntity(dto);
        NetworkAddress created = networkAddressService.createNetworkAddress(entity);
        if (created == null) {
            return ApiResult.error("创建失败");
        }
        return ApiResult.success("创建成功", NetworkAddressConverter.INSTANCE.toDetailVo(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取网络地址详情", description = "根据ID获取网络地址详情")
    @OperationLogAnnotation(module = "网络地址管理", type = "QUERY", description = "根据ID获取网络地址详情")
    public ApiResult<NetworkAddressDetailVo> getById(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id) {
        NetworkAddress entity = networkAddressService.getById(id);
        if (entity == null) {
            return ApiResult.error("网络地址不存在");
        }
        return ApiResult.success(NetworkAddressConverter.INSTANCE.toDetailVo(entity));
    }

    @GetMapping
    @Operation(summary = "分页查询网络地址列表", description = "分页查询（支持按 network/address 模糊筛选）")
    @OperationLogAnnotation(module = "网络地址管理", type = "QUERY", description = "分页查询网络地址列表")
    public ApiResult<Page<NetworkAddressPageVo>> page(
            @Schema(description = "当前页", example = "1") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Schema(description = "每页条数", example = "10") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Schema(description = "network（模糊）") @RequestParam(name = "network", required = false) String network,
            @Schema(description = "address（模糊）") @RequestParam(name = "address", required = false) String address) {
        Page<NetworkAddressPageVo> pageVo = networkAddressService.pageNetworkAddresses(current, size, network, address);
        return ApiResult.success(pageVo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新网络地址", description = "更新网络地址信息")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "网络地址管理", type = "UPDATE", description = "更新网络地址信息")
    public ApiResult<NetworkAddressDetailVo> update(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id,
            @Valid @RequestBody UpdateNetworkAddressDto dto) {
        dto.setId(id);
        NetworkAddress existing = networkAddressService.getById(id);
        if (existing == null) {
            return ApiResult.error("网络地址不存在");
        }
        NetworkAddress entity = NetworkAddressConverter.INSTANCE.toEntity(dto);
        entity.setId(id);
        if (!networkAddressService.updateById(entity)) {
            return ApiResult.error("更新失败");
        }
        NetworkAddress updated = networkAddressService.getById(id);
        return ApiResult.success("更新成功", NetworkAddressConverter.INSTANCE.toDetailVo(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除网络地址", description = "根据ID删除网络地址")
    @Transactional(rollbackFor = Exception.class)
    @OperationLogAnnotation(module = "网络地址管理", type = "DELETE", description = "根据ID删除网络地址")
    public ApiResult<Void> delete(
            @Schema(description = "主键ID", example = "1") @PathVariable("id") Long id) {
        NetworkAddress existing = networkAddressService.getById(id);
        if (existing == null) {
            return ApiResult.error("网络地址不存在");
        }
        if (!networkAddressService.removeById(id)) {
            return ApiResult.error("删除失败");
        }
        return ApiResult.success("删除成功");
    }
}

