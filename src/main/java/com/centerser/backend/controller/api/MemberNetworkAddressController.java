package com.centerser.backend.controller.api;

import com.centerser.backend.converter.NetworkAddressConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.entity.network_address.vo.NetworkAddressPageVo;
import com.centerser.backend.service.NetworkAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台会员-网络地址查询Controller
 */
@RestController
@RequestMapping("/member/network-addresses")
@Tag(name = "前台-网络地址", description = "前台用户查询网络地址信息")
public class MemberNetworkAddressController {

    private final NetworkAddressService networkAddressService;

    public MemberNetworkAddressController(NetworkAddressService networkAddressService) {
        this.networkAddressService = networkAddressService;
    }

    @GetMapping
    @Operation(summary = "查询所有网络地址", description = "前台用户查询所有网络地址信息")
    public ApiResult<List<NetworkAddressPageVo>> listAll() {
        List<NetworkAddress> list = networkAddressService.list();
        return ApiResult.success(NetworkAddressConverter.INSTANCE.toPageVoList(list));
    }
}