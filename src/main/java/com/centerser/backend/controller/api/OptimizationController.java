package com.centerser.backend.controller.api;

import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.optimization.dto.SubmitOptimizationDto;
import com.centerser.backend.entity.optimization.vo.OptimizationRecordVo;
import com.centerser.backend.service.OptimizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "优化模块", description = "会员优化相关接口")
@RestController
@RequestMapping("/member/optimization")
public class OptimizationController {

    @Autowired
    private OptimizationService optimizationService;

    @Operation(summary = "创建优化", description = "系统自动从商品列表随机选择商品，扣除商品价格，生成优化记录（状态：已提交）")
    @PostMapping("/create")
    public ApiResult<OptimizationRecordVo> createOptimization() {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        OptimizationRecordVo vo = optimizationService.createOptimization(memberId);
        return ApiResult.success(vo);
    }

    @Operation(summary = "提交优化完成", description = "将利润并入任务佣金，返还商品金额到余额，命中连单时调整余额至目标金额，任务完成数+1")
    @PostMapping("/submit")
    public ApiResult<OptimizationRecordVo> submitOptimization(
            @Valid @RequestBody SubmitOptimizationDto dto) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        OptimizationRecordVo vo = optimizationService.submitOptimization(memberId, dto);
        return ApiResult.success(vo);
    }

    @Operation(summary = "获取优化记录列表", description = "分页查询会员的优化记录")
    @GetMapping("/list")
    public ApiResult<Page<OptimizationRecordVo>> listOptimizations(
            @Parameter(description = "当前页") @RequestParam(name = "current", defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(name = "size", defaultValue = "10") Long size,
            @Parameter(description = "状态筛选：submitted-已提交, completed-已完成")
            @RequestParam(name = "status", required = false) String status) {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        Page<OptimizationRecordVo> page = optimizationService.pageOptimizations(memberId, current, size, status);
        return ApiResult.success(page);
    }

    @Operation(summary = "重置任务进度", description = "将当前周期已完成任务数归零，允许开始新的优化周期（进度>0%时可重置，包括100%）")
    @PostMapping("/reset")
    public ApiResult<Void> resetTaskProgress() {
        Long memberId = StpMemberUtil.STP_MEMBER.getLoginIdAsLong();
        optimizationService.resetTaskProgress(memberId);
        return ApiResult.success(null);
    }
}
