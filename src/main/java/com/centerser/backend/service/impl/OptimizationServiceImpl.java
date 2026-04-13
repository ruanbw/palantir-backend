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

        // 2. 验证总余额 >= 100（availableBalance + taskCommission + downlineCommission）
        BigDecimal availableBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        BigDecimal taskCommission = member.getTaskCommission() == null ? BigDecimal.ZERO : member.getTaskCommission();
        BigDecimal downlineCommission = member.getDownlineCommission() == null ? BigDecimal.ZERO : member.getDownlineCommission();
        BigDecimal totalBalance = availableBalance.add(taskCommission).add(downlineCommission);
        if (totalBalance.compareTo(MIN_OPTIMIZATION_BALANCE) < 0) {
            throw new RuntimeException("Minimum balance for optimization is 100, current balance: " + totalBalance);
        }

        // 3. 验证任务进度 < 100%
        MemberTaskProgressVo taskProgress = memberTaskService.getTaskProgress(memberId);
        if (Boolean.FALSE.equals(taskProgress.getCanOptimize())) {
            throw new RuntimeException(taskProgress.getCannotOptimizeReason());
        }

        // 4. 从商品列表中随机选择一个商品
        Product product = getRandomProduct();
        if (product == null) {
            throw new RuntimeException("No products available");
        }

        // 5. 验证总余额 >= 商品价格
        BigDecimal productPrice = product.getPrice();
        if (productPrice == null) {
            throw new RuntimeException("Product price error");
        }
        if (totalBalance.compareTo(productPrice) < 0) {
            throw new RuntimeException("Insufficient balance, required: " + productPrice + ", current balance: " + totalBalance);
        }

        // 6. 计算利润 = 商品价格 × VIP佣金比例 / 100
        BigDecimal profit = calculateProfit(member.getVipLevel(), productPrice);

        // 7. 扣除会员余额（商品价格）：优先taskCommission，再downlineCommission，最后availableBalance
        BigDecimal commissionToDeduct = taskCommission.compareTo(productPrice) >= 0 ? productPrice : taskCommission;
        BigDecimal remainingAfterTask = productPrice.subtract(commissionToDeduct);
        BigDecimal downlineToDeduct = downlineCommission.compareTo(remainingAfterTask) >= 0 ? remainingAfterTask : downlineCommission;
        BigDecimal balanceToDeduct = productPrice.subtract(commissionToDeduct).subtract(downlineToDeduct);

        LambdaUpdateWrapper<Member> balanceUw = new LambdaUpdateWrapper<>();
        balanceUw.eq(Member::getId, memberId);
        if (commissionToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            balanceUw.ge(Member::getTaskCommission, commissionToDeduct);
            balanceUw.setSql("task_commission = task_commission - " + commissionToDeduct.toPlainString());
        }
        if (downlineToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            balanceUw.ge(Member::getDownlineCommission, downlineToDeduct);
            balanceUw.setSql("downline_commission = downline_commission - " + downlineToDeduct.toPlainString());
        }
        if (balanceToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            balanceUw.ge(Member::getAvailableBalance, balanceToDeduct);
            balanceUw.setSql("available_balance = available_balance - " + balanceToDeduct.toPlainString());
        }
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
        record.setOldBalance(totalBalance);
        record.setNewBalance(totalBalance.subtract(productPrice));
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

        // 3. 增加会员任务佣金（利润金额）
        BigDecimal profit = record.getProfit();
        LambdaUpdateWrapper<Member> commissionUw = new LambdaUpdateWrapper<>();
        commissionUw.eq(Member::getId, memberId);
        commissionUw.setSql("task_commission = task_commission + " + profit.toPlainString());
        commissionUw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, commissionUw) == 0) {
            throw new RuntimeException("Failed to increase task commission");
        }

        // 4. 返还会员余额（商品金额）
        BigDecimal productPrice = record.getProductPrice();
        LambdaUpdateWrapper<Member> balanceUw = new LambdaUpdateWrapper<>();
        balanceUw.eq(Member::getId, memberId);
        balanceUw.setSql("available_balance = available_balance + " + productPrice.toPlainString());
        balanceUw.set(Member::getUpdateAt, LocalDateTime.now());

        if (memberMapper.update(null, balanceUw) == 0) {
            throw new RuntimeException("Failed to return balance");
        }

        // 5. 连单处理：命中连单时，将余额直接设置为目标金额
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("Member not found");
        }
        BigDecimal chainTarget = resolveChainTargetAmount(member);
        if (chainTarget != null) {
            LambdaUpdateWrapper<Member> chainUw = new LambdaUpdateWrapper<>();
            chainUw.eq(Member::getId, memberId);
            chainUw.set(Member::getAvailableBalance, chainTarget);
            chainUw.set(Member::getUpdateAt, LocalDateTime.now());
            if (memberMapper.update(null, chainUw) == 0) {
                throw new RuntimeException("连单余额调整失败，请重试");
            }
            log.info("会员[{}]命中连单，任务序号[{}]，余额已调整至[{}]",
                    memberId, (member.getCompletedTasks() != null ? member.getCompletedTasks() : 0) + 1, chainTarget);
        }

        // 6. 更新任务进度（completedTasks++）
        memberTaskService.updateTaskProgress(memberId, 1);

        // 7. 更新优化记录状态为 COMPLETED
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
     * 从商品列表中随机选择一个商品
     */
    private Product getRandomProduct() {
        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }
        // 随机选择一个商品
        int randomIndex = (int) (Math.random() * products.size());
        return products.get(randomIndex);
    }

    /**
     * 判断当前即将创建的任务是否为连单，并返回目标余额
     *
     * @param member 会员实体
     * @return 连单目标金额，非连单返回 null
     */
    private BigDecimal resolveChainTargetAmount(Member member) {
        int nextTask = (member.getCompletedTasks() != null ? member.getCompletedTasks() : 0) + 1;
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
