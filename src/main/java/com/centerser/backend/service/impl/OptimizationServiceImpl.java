package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.vo.MemberTaskProgressVo;
import com.centerser.backend.entity.optimization.OptimizationRecord;
import com.centerser.backend.entity.optimization.OptimizationStatusEnum;
import com.centerser.backend.entity.optimization.dto.SubmitOptimizationDto;
import com.centerser.backend.entity.optimization.vo.OptimizationRecordVo;
import com.centerser.backend.entity.product.Product;
import com.centerser.backend.entity.public_config.PublicConfig;
import com.centerser.backend.entity.viplevel.VipLevelEnum;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.mapper.OptimizationRecordMapper;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.MemberTaskService;
import com.centerser.backend.service.OptimizationService;
import com.centerser.backend.service.ProductService;
import com.centerser.backend.service.PublicConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OptimizationServiceImpl implements OptimizationService {

    private static final BigDecimal MIN_OPTIMIZATION_BALANCE = new BigDecimal("100");

    @Autowired
    private OptimizationRecordMapper optimizationRecordMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberTaskService memberTaskService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PublicConfigService publicConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OptimizationRecordVo createOptimization(Long memberId) {
        // 1. 验证会员存在
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("Member not found");
        }

        // 2. 验证上班状态
        if (!memberService.isWithdrawGrabShiftOn()) {
            throw new RuntimeException("Service is currently unavailable, please try again later");
        }

        // 2. 验证可用余额 >= 100
        BigDecimal availableBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        if (availableBalance.compareTo(MIN_OPTIMIZATION_BALANCE) < 0) {
            throw new RuntimeException("Minimum balance for optimization is 100, current balance: " + availableBalance);
        }

        // 3. 验证任务进度 < 100%
        MemberTaskProgressVo taskProgress = memberTaskService.getTaskProgress(memberId);
        if (Boolean.FALSE.equals(taskProgress.getCanOptimize())) {
            throw new RuntimeException(taskProgress.getCannotOptimizeReason());
        }

        // 4. 从商品列表中随机选择一个商品
        Product product = getRandomProduct(availableBalance);
        if (product == null) {
            throw new RuntimeException("No products available");
        }

        // 5. 验证可用余额 >= 商品价格
        BigDecimal productPrice = product.getPrice();
        if (productPrice == null) {
            throw new RuntimeException("Product price error");
        }
        if (availableBalance.compareTo(productPrice) < 0) {
            throw new RuntimeException("Insufficient balance, required: " + productPrice + ", current balance: " + availableBalance);
        }

        // 6. 计算利润 = 商品价格 × VIP佣金比例 / 100
        BigDecimal profit = calculateProfit(member.getVipLevel(), productPrice);

        // 7. 扣除会员可用余额（商品价格）
        LambdaUpdateWrapper<Member> balanceUw = new LambdaUpdateWrapper<>();
        balanceUw.eq(Member::getId, memberId);
        balanceUw.ge(Member::getAvailableBalance, productPrice);
        balanceUw.setSql("available_balance = available_balance - " + productPrice.toPlainString());
        balanceUw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, balanceUw) == 0) {
            throw new RuntimeException("Balance deduction failed, please try again");
        }

        // 8. 创建优化记录（状态：SUBMITTED）
        OptimizationRecord record = new OptimizationRecord();
        record.setMemberId(memberId);
        record.setProductId(product.getId());
        record.setProductName(product.getProductName());
        record.setProductPrice(productPrice);
        record.setProductImage(product.getPreviewImage());
        record.setProfit(profit);
        record.setCommissionRate(getCommissionRate(member.getVipLevel()));
        record.setStatus(OptimizationStatusEnum.SUBMITTED.getValue());
        record.setOldBalance(availableBalance);
        record.setNewBalance(availableBalance.subtract(productPrice));
        record.setSubmitAt(LocalDateTime.now());
        record.setCreateAt(LocalDateTime.now());
        record.setUpdateAt(LocalDateTime.now());

        if (optimizationRecordMapper.insert(record) != 1) {
            throw new RuntimeException("Failed to create optimization record");
        }

        log.info("会员[{}]创建优化记录成功，商品[{}]，价格[{}]，利润[{}]",
                memberId, product.getProductName(), productPrice, profit);

        return convertToVo(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OptimizationRecordVo submitOptimization(Long memberId, SubmitOptimizationDto dto) {
        // 1. 验证优化记录存在且属于当前会员
        OptimizationRecord record = optimizationRecordMapper.selectById(dto.getOptimizationId());
        if (record == null) {
            throw new RuntimeException("Optimization record not found");
        }
        if (!record.getMemberId().equals(memberId)) {
            throw new RuntimeException("Unauthorized to operate this optimization record");
        }

        // 2. 验证状态为 SUBMITTED
        if (!OptimizationStatusEnum.SUBMITTED.getValue().equals(record.getStatus())) {
            throw new RuntimeException("Optimization record status incorrect, current status: " + record.getStatus());
        }

        // 3. 增加会员任务佣金（利润金额），同时利润也加入可用余额
        BigDecimal profit = record.getProfit();
        BigDecimal productPrice = record.getProductPrice();

        LambdaUpdateWrapper<Member> commissionUw = new LambdaUpdateWrapper<>();
        commissionUw.eq(Member::getId, memberId);
        commissionUw.setSql("task_commission = task_commission + " + profit.toPlainString());
        commissionUw.setSql("available_balance = available_balance + " + profit.toPlainString());
        commissionUw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, commissionUw) == 0) {
            throw new RuntimeException("Failed to increase task commission and balance");
        }

        // 4. 查询最新会员信息（用于下级佣金和连单判断）
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("Member not found");
        }

        // 5. 下级佣金：下级完成优化时，利润 × 下级佣金参数，累加到上级的下级佣金和可用余额
        if (member.getParentMemberId() != null) {
            PublicConfig config = publicConfigService.get();
            BigDecimal commissionPercent = config != null ? config.getParentRebatePercent() : null;
            if (commissionPercent != null && commissionPercent.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal commission = profit.multiply(commissionPercent)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                if (commission.compareTo(BigDecimal.ZERO) > 0) {
                    LambdaUpdateWrapper<Member> parentUw = new LambdaUpdateWrapper<>();
                    parentUw.eq(Member::getId, member.getParentMemberId());
                    parentUw.setSql("downline_commission = downline_commission + " + commission.toPlainString());
                    parentUw.setSql("available_balance = available_balance + " + commission.toPlainString());
                    parentUw.set(Member::getUpdateAt, LocalDateTime.now());
                    memberMapper.update(null, parentUw);
                    log.info("下级佣金：会员[{}]完成优化，上级[{}]获得佣金[{}]，利润[{}]，佣金比例[{}%]",
                            memberId, member.getParentMemberId(), commission, profit, commissionPercent);
                }
            }
        }

        // 6. 返还会员余额（商品金额）
        LambdaUpdateWrapper<Member> balanceUw = new LambdaUpdateWrapper<>();
        balanceUw.eq(Member::getId, memberId);
        balanceUw.setSql("available_balance = available_balance + " + productPrice.toPlainString());
        balanceUw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, balanceUw) == 0) {
            throw new RuntimeException("Failed to return balance");
        }

        // 7. 连单处理：命中连单时，将余额直接设置为目标金额
        BigDecimal chainTarget = resolveChainTargetAmount(member);
        if (chainTarget != null) {
            boolean isNegativeChainFreeze = chainTarget.compareTo(BigDecimal.ZERO) < 0;
            LambdaUpdateWrapper<Member> chainUw = new LambdaUpdateWrapper<>();
            chainUw.eq(Member::getId, memberId);
            if (isNegativeChainFreeze) {
                // 负金额连单：冻结全部当前可用余额，并将可用余额设为负数目标
                chainUw.setSql("frozen_amount = frozen_amount + available_balance");
                chainUw.setSql("chain_frozen_amount = chain_frozen_amount + available_balance");
                chainUw.set(Member::getAvailableBalance, chainTarget);
            } else {
                chainUw.set(Member::getAvailableBalance, chainTarget);
            }
            chainUw.set(Member::getUpdateAt, LocalDateTime.now());
            if (memberMapper.update(null, chainUw) == 0) {
                throw new RuntimeException("连单余额调整失败，请重试");
            }
            log.info("会员[{}]命中连单（提前触发），下一任务序号[{}]，余额已调整至[{}]，负金额冻结[{}]",
                    memberId, (member.getCompletedTasks() != null ? member.getCompletedTasks() : 0) + 2, chainTarget, isNegativeChainFreeze);
        }

        // 8. 更新任务进度（completedTasks++）
        memberTaskService.updateTaskProgress(memberId, 1);

        // 9. 更新优化记录状态为 COMPLETED
        LambdaUpdateWrapper<OptimizationRecord> recordUw = new LambdaUpdateWrapper<>();
        recordUw.eq(OptimizationRecord::getId, record.getId());
        recordUw.set(OptimizationRecord::getStatus, OptimizationStatusEnum.COMPLETED.getValue());
        recordUw.set(OptimizationRecord::getCompleteAt, LocalDateTime.now());
        recordUw.set(OptimizationRecord::getUpdateAt, LocalDateTime.now());

        if (optimizationRecordMapper.update(null, recordUw) == 0) {
            throw new RuntimeException("Failed to update optimization record status");
        }

        // 刷新记录
        record = optimizationRecordMapper.selectById(record.getId());

        log.info("会员[{}]提交优化完成，记录ID[{}]，利润[{}]，商品金额[{}]",
                memberId, record.getId(), profit, productPrice);

        return convertToVo(record);
    }

    @Override
    public Page<OptimizationRecordVo> pageOptimizations(Long memberId, Long current, Long size, String status) {
        Page<OptimizationRecord> page = new Page<>(current, size);
        QueryWrapper<OptimizationRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("member_id", memberId);
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_at");

        Page<OptimizationRecord> result = new Page<>();
        result.setCurrent(current);
        result.setSize(size);
        result.setRecords(optimizationRecordMapper.selectList(queryWrapper));
        result.setTotal(optimizationRecordMapper.selectCount(queryWrapper));

        List<OptimizationRecordVo> voList = result.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());

        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public Page<OptimizationRecordVo> pageByMemberId(Long memberId, Long current, Long size) {
        Page<OptimizationRecord> page = new Page<>(current, size);
        QueryWrapper<OptimizationRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("member_id", memberId);
        queryWrapper.orderByDesc("create_at");

        Page<OptimizationRecord> result = optimizationRecordMapper.selectPage(page, queryWrapper);
        List<OptimizationRecordVo> voList = result.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());

        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetTaskProgress(Long memberId) {
        memberTaskService.resetTaskProgress(memberId);
    }

    /**
     * 从商品列表中选择一个价格接近可用余额的商品
     * 优先从 [availableBalance * low%, availableBalance * high%] 区间内随机选择
     * 若无符合区间的商品，则选择价格最接近可用余额的（且不超过可用余额）
     */
    private Product getRandomProduct(BigDecimal availableBalance) {
        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }

        // 过滤掉价格超过可用余额的商品
        List<Product> affordable = products.stream()
                .filter(p -> p.getPrice() != null && p.getPrice().compareTo(availableBalance) <= 0)
                .toList();

        if (affordable.isEmpty()) {
            return null;
        }

        // 从 PublicConfig 读取价格百分比区间
        PublicConfig config = publicConfigService.get();
        BigDecimal lowPercent = config != null && config.getProductLowWeightPercent() != null
                ? config.getProductLowWeightPercent() : BigDecimal.ZERO;
        BigDecimal highPercent = config != null && config.getProductHighPercent() != null
                ? config.getProductHighPercent() : new BigDecimal("100");

        BigDecimal lowPrice = availableBalance.multiply(lowPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal highPrice = availableBalance.multiply(highPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // 筛选价格在区间内的商品
        List<Product> inRange = affordable.stream()
                .filter(p -> p.getPrice().compareTo(lowPrice) >= 0 && p.getPrice().compareTo(highPrice) <= 0)
                .toList();

        if (!inRange.isEmpty()) {
            // 区间内有商品，随机选一个
            int randomIndex = (int) (Math.random() * inRange.size());
            return inRange.get(randomIndex);
        }

        // 无符合区间的商品，选价格最接近可用余额的
        return affordable.stream()
                .min((p1, p2) -> {
                    BigDecimal diff1 = availableBalance.subtract(p1.getPrice()).abs();
                    BigDecimal diff2 = availableBalance.subtract(p2.getPrice()).abs();
                    return diff1.compareTo(diff2);
                })
                .orElse(null);
    }

    /**
     * 连单提前触发：在当前单完成时，检查下一单是否匹配连单配置。
     * 例如 chain1="3" 表示在第 2 单完成时（即将进入第 3 单）触发连单。
     *
     * @param member 会员实体
     * @return 连单目标金额，非连单返回 null
     */
    private BigDecimal resolveChainTargetAmount(Member member) {
        int nextTask = (member.getCompletedTasks() != null ? member.getCompletedTasks() : 0) + 2;
        String nextTaskStr = String.valueOf(nextTask);

        if (nextTaskStr.equals(member.getChain1()) && member.getChain1Amount() != null) {
            return member.getChain1Amount();
        }
        if (nextTaskStr.equals(member.getChain2()) && member.getChain2Amount() != null) {
            return member.getChain2Amount();
        }
        if (nextTaskStr.equals(member.getChain3()) && member.getChain3Amount() != null) {
            return member.getChain3Amount();
        }
        return null;
    }

    /**
     * 根据VIP等级和商品价格计算利润
     */
    private BigDecimal calculateProfit(Long vipLevelId, BigDecimal productPrice) {
        BigDecimal commissionRate = getCommissionRate(vipLevelId);
        return productPrice
                .multiply(commissionRate)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
    }

    /**
     * 获取VIP等级对应的佣金比例
     */
    private BigDecimal getCommissionRate(Long vipLevelId) {
        PublicConfig config = publicConfigService.get();
        if (config == null) {
            return BigDecimal.ZERO;
        }

        VipLevelEnum vipLevel = VipLevelEnum.getById(vipLevelId);
        if (vipLevel == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal rate = switch (vipLevel.getTier()) {
            case "lv1" -> config.getLv1CommissionPercent();
            case "lv2" -> config.getLv2CommissionPercent();
            case "lv3" -> config.getLv3CommissionPercent();
            case "lv4" -> config.getLv4CommissionPercent();
            default -> BigDecimal.ZERO;
        };

        return rate != null ? rate : BigDecimal.ZERO;
    }

    /**
     * 将实体转换为VO
     */
    private OptimizationRecordVo convertToVo(OptimizationRecord record) {
        OptimizationRecordVo vo = new OptimizationRecordVo();
        vo.setId(record.getId());
        vo.setProductName(record.getProductName());
        vo.setProductPrice(record.getProductPrice());
        vo.setProductImage(record.getProductImage());
        vo.setProfit(record.getProfit());
        vo.setCommissionRate(record.getCommissionRate());
        vo.setStatus(record.getStatus());

        // 状态描述
        OptimizationStatusEnum statusEnum = OptimizationStatusEnum.getByValue(record.getStatus());
        vo.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : record.getStatus());

        vo.setOldBalance(record.getOldBalance());
        vo.setNewBalance(record.getNewBalance());
        vo.setSubmitAt(record.getSubmitAt());
        vo.setCompleteAt(record.getCompleteAt());
        vo.setCreateAt(record.getCreateAt());

        return vo;
    }
}
