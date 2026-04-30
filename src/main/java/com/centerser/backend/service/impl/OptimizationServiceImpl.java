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
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OptimizationServiceImpl implements OptimizationService {

    private static final BigDecimal MIN_OPTIMIZATION_BALANCE = new BigDecimal("100");
    private static final BigDecimal MIN_NEW_USER_BALANCE = new BigDecimal("50");
    private static final BigDecimal FORMAL_PRICE_OFFSET = new BigDecimal("100");
    private static final double USED_PRODUCT_WEIGHT_FACTOR = 0.1;
    private static final ZoneId ZONE_SYDNEY = ZoneId.of("Australia/Sydney");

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

        // 1.1 检查是否已有未提交的优化记录，有则直接返回
        OptimizationRecord existingRecord = optimizationRecordMapper.getLatestSubmittedByMemberId(memberId);
        if (existingRecord != null) {
            log.info("会员[{}]已有未提交的优化记录[{}]，直接返回", memberId, existingRecord.getId());
            return convertToVo(existingRecord);
        }

        // 2. 验证上班状态
        if (!memberService.isWithdrawGrabShiftOn()) {
            throw new RuntimeException("Service is currently unavailable, please try again later");
        }

        // 2.1 验证可用余额：新用户（注册一天内）>= 50，其他用户 >= 100
        BigDecimal availableBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        boolean isNewUserFirstDay = member.getCreateAt() != null
                && member.getCreateAt().toLocalDate().equals(LocalDateTime.now(java.time.ZoneOffset.UTC).toLocalDate());
        BigDecimal minBalance = isNewUserFirstDay ? MIN_NEW_USER_BALANCE : MIN_OPTIMIZATION_BALANCE;
        if (availableBalance.compareTo(minBalance) < 0) {
            throw new RuntimeException("Insufficient balance (minimum " + minBalance.toPlainString() + " required), current balance: " + availableBalance);
        }

        // 3. 验证任务进度 < 100%
        MemberTaskProgressVo taskProgress = memberTaskService.getTaskProgress(memberId);
        if (Boolean.FALSE.equals(taskProgress.getCanOptimize())) {
            throw new RuntimeException(taskProgress.getCannotOptimizeReason());
        }

        // 4. 选择商品
        Product product;
        if ("test".equals(member.getAccountKind())) {
            product = getTargetedProduct(member, availableBalance);
        } else {
            BigDecimal targetPrice = availableBalance.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            product = selectFormalProduct(memberId, availableBalance, targetPrice);
        }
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
        balanceUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));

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
        record.setSubmitAt(LocalDateTime.now(ZONE_SYDNEY));
        record.setCreateAt(LocalDateTime.now(ZONE_SYDNEY));
        record.setUpdateAt(LocalDateTime.now(ZONE_SYDNEY));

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

        // 2.1 CAS 锁定记录状态为 COMPLETED，防止并发重复提交
        LambdaUpdateWrapper<OptimizationRecord> lockUw = new LambdaUpdateWrapper<>();
        lockUw.eq(OptimizationRecord::getId, record.getId());
        lockUw.eq(OptimizationRecord::getStatus, OptimizationStatusEnum.SUBMITTED.getValue());
        lockUw.set(OptimizationRecord::getStatus, OptimizationStatusEnum.COMPLETED.getValue());
        lockUw.set(OptimizationRecord::getCompleteAt, LocalDateTime.now(ZONE_SYDNEY));
        lockUw.set(OptimizationRecord::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));

        if (optimizationRecordMapper.update(null, lockUw) == 0) {
            log.warn("会员[{}]优化记录[{}]并发重复提交被拦截", memberId, dto.getOptimizationId());
            throw new RuntimeException("该优化记录正在处理中，请勿重复提交");
        }

        // 2.2 验证可用余额不为负数
        Member currentMember = memberMapper.selectById(memberId);
        if (currentMember != null && currentMember.getAvailableBalance() != null
                && currentMember.getAvailableBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Insufficient balance, please recharge before submitting");
        }

        // 3. 增加会员任务佣金（利润金额），同时利润也加入可用余额
        BigDecimal profit = record.getProfit();
        BigDecimal productPrice = record.getProductPrice();

        LambdaUpdateWrapper<Member> commissionUw = new LambdaUpdateWrapper<>();
        commissionUw.eq(Member::getId, memberId);
        commissionUw.setSql("task_commission = task_commission + " + profit.toPlainString());
        commissionUw.setSql("available_balance = available_balance + " + profit.toPlainString());
        commissionUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));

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
                    parentUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));
                    memberMapper.update(null, parentUw);
                    log.info("下级佣金：会员[{}]完成优化，上级[{}]获得佣金[{}]，利润[{}]，佣金比例[{}%]",
                            memberId, member.getParentMemberId(), commission, profit, commissionPercent);
                }
            }
        }

        // 6. 返还会员余额（商品金额），连单预创建记录跳过（创建时未扣除）
        boolean isChainPrecreated = "chain_precreated".equals(record.getRecordType());
        if (!isChainPrecreated) {
            LambdaUpdateWrapper<Member> balanceUw = new LambdaUpdateWrapper<>();
            balanceUw.eq(Member::getId, memberId);
            balanceUw.setSql("available_balance = available_balance + " + productPrice.toPlainString());
            balanceUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));

            if (memberMapper.update(null, balanceUw) == 0) {
                throw new RuntimeException("Failed to return balance");
            }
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
            chainUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));
            if (memberMapper.update(null, chainUw) == 0) {
                throw new RuntimeException("连单余额调整失败，请重试");
            }
            log.info("会员[{}]命中连单（提前触发），下一任务序号[{}]，余额已调整至[{}]，负金额冻结[{}]",
                    memberId, (member.getCompletedTasks() != null ? member.getCompletedTasks() : 0) + 2, chainTarget, isNegativeChainFreeze);
        }

        // 8. 更新任务进度（completedTasks++）
        memberTaskService.updateTaskProgress(memberId, 1);

        // 9. 状态已在步骤 2.1 通过 CAS 更新，此处仅刷新记录
        record = optimizationRecordMapper.selectById(record.getId());

        log.info("会员[{}]提交优化完成，记录ID[{}]，利润[{}]，商品金额[{}]",
                memberId, record.getId(), profit, productPrice);

        // 10. 连单预创建下一条优化记录
        if (chainTarget != null) {
            try {
                boolean isNegativeChain = chainTarget.compareTo(BigDecimal.ZERO) < 0;
                preInsertChainOptimizationRecord(memberId, chainTarget, isNegativeChain);
                log.info("会员[{}]连单预创建优化记录成功，chainTarget[{}]", memberId, chainTarget);
            } catch (Exception e) {
                log.warn("连单预创建优化记录失败，会员[{}]，chainTarget[{}]，错误: {}",
                        memberId, chainTarget, e.getMessage());
            }
        }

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
     * 测试用户智能商品选择：根据目标 taskCommission 和剩余任务数计算目标商品价格，
     * 选择最接近目标价格的可选商品。
     */
    private Product getTargetedProduct(Member member, BigDecimal availableBalance) {
        PublicConfig config = publicConfigService.get();
        if (config == null) {
            return getRandomProduct(availableBalance);
        }

        VipLevelEnum vipLevel = VipLevelEnum.getById(member.getVipLevel());
        if (vipLevel == null) {
            return getRandomProduct(availableBalance);
        }

        long totalTasks = config.getTaskByTier(vipLevel.getTier());
        BigDecimal commissionRate = getCommissionRate(member.getVipLevel());

        int completedTasks = member.getCompletedTasks() != null ? member.getCompletedTasks() : 0;
        int remainingTasks = (int) totalTasks - completedTasks;

        if (remainingTasks <= 0 || commissionRate.compareTo(BigDecimal.ZERO) == 0) {
            return getRandomProduct(availableBalance);
        }

        // 目标 taskCommission（包含连单赠送），每次随机选取
        BigDecimal[] targets = {new BigDecimal("265"), new BigDecimal("270"), new BigDecimal("275")};
        BigDecimal targetTotalCommission = targets[(int) (Math.random() * targets.length)];
        BigDecimal currentCommission = member.getTaskCommission() != null
                ? member.getTaskCommission() : BigDecimal.ZERO;

        BigDecimal remaining = targetTotalCommission.subtract(currentCommission);

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            return getLowestPriceProduct(availableBalance);
        }

        // 目标每任务利润 = remaining / remainingTasks
        BigDecimal targetProfitPerTask = remaining.divide(
                BigDecimal.valueOf(remainingTasks), 4, RoundingMode.HALF_UP);

        // 反算目标商品价格 = 目标利润 / (佣金比例 / 100)
        BigDecimal targetPrice = targetProfitPerTask.multiply(BigDecimal.valueOf(100))
                .divide(commissionRate, 2, RoundingMode.HALF_UP);

        return selectWeightedProduct(member.getId(), availableBalance, targetPrice, (int) totalTasks);
    }

    /**
     * 从价格不超过 availableBalance 的商品中，以加权随机方式选择商品。
     * 价格越接近 targetPrice 权重越高，当前任务周期内已用商品降权处理。
     */
    private Product selectWeightedProduct(Long memberId, BigDecimal availableBalance, BigDecimal targetPrice, int limitTasks) {
        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }

        List<Product> affordable = products.stream()
                .filter(p -> p.getPrice() != null && p.getPrice().compareTo(availableBalance) <= 0)
                .collect(Collectors.toList());

        if (affordable.isEmpty()) {
            return null;
        }

        if (affordable.size() == 1) {
            return affordable.get(0);
        }

        // 按与目标价格的距离排序
        affordable.sort((p1, p2) -> {
            BigDecimal dist1 = targetPrice.subtract(p1.getPrice()).abs();
            BigDecimal dist2 = targetPrice.subtract(p2.getPrice()).abs();
            return dist1.compareTo(dist2);
        });

        // 取距离最近的前 10 个商品
        int topK = Math.min(10, affordable.size());
        List<Product> candidates = affordable.subList(0, topK);

        // 查询当前任务周期内已用商品ID，用于降权
        Set<Long> usedProductIds = Set.of();
        if (memberId != null && limitTasks > 0) {
            QueryWrapper<OptimizationRecord> qw = new QueryWrapper<>();
            qw.eq("member_id", memberId);
            qw.orderByDesc("create_at");
            qw.last("LIMIT " + limitTasks);
            usedProductIds = optimizationRecordMapper.selectList(qw).stream()
                    .map(OptimizationRecord::getProductId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }

        // 反距离加权随机选择，已用商品降权
        double[] weights = new double[topK];
        double totalWeight = 0;
        for (int i = 0; i < topK; i++) {
            BigDecimal distance = targetPrice.subtract(candidates.get(i).getPrice()).abs();
            weights[i] = 1.0 / (distance.doubleValue() + 1);
            if (usedProductIds.contains(candidates.get(i).getId())) {
                weights[i] *= USED_PRODUCT_WEIGHT_FACTOR;
            }
            totalWeight += weights[i];
        }

        double random = Math.random() * totalWeight;
        double cumulative = 0;
        for (int i = 0; i < topK; i++) {
            cumulative += weights[i];
            if (random < cumulative) {
                return candidates.get(i);
            }
        }

        return candidates.get(0);
    }

    /**
     * 商品选择：在目标价格 ±100 范围内均匀随机选择商品，排除已用过的商品，范围内无商品时回退到加权选择。
     */
    private Product selectFormalProduct(Long memberId, BigDecimal availableBalance, BigDecimal targetPrice) {
        BigDecimal lowerBound = targetPrice.subtract(FORMAL_PRICE_OFFSET).max(BigDecimal.ZERO);
        BigDecimal upperBound = targetPrice.add(FORMAL_PRICE_OFFSET).min(availableBalance);

        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }

        // 查询该会员已用过的商品ID
        QueryWrapper<OptimizationRecord> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        qw.select("DISTINCT product_id");
        List<Long> usedProductIds = optimizationRecordMapper.selectList(qw).stream()
                .map(OptimizationRecord::getProductId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        List<Product> inRange = products.stream()
                .filter(p -> p.getPrice() != null)
                .filter(p -> p.getPrice().compareTo(lowerBound) >= 0)
                .filter(p -> p.getPrice().compareTo(upperBound) <= 0)
                .filter(p -> !usedProductIds.contains(p.getId()))
                .collect(Collectors.toList());

        // 区间内所有商品都已用过，去掉去重限制重新筛选
        if (inRange.isEmpty() && !usedProductIds.isEmpty()) {
            log.info("会员[{}]在价格区间[{}, {}]内的商品已全部使用过，允许重复选择", memberId, lowerBound, upperBound);
            inRange = products.stream()
                    .filter(p -> p.getPrice() != null)
                    .filter(p -> p.getPrice().compareTo(lowerBound) >= 0)
                    .filter(p -> p.getPrice().compareTo(upperBound) <= 0)
                    .collect(Collectors.toList());
        }

        if (inRange.isEmpty()) {
            log.info("会员[{}]在价格区间[{}, {}]内无可用商品，回退到加权选择", memberId, lowerBound, upperBound);
            return selectWeightedProduct(memberId, availableBalance, targetPrice, 0);
        }

        if (inRange.size() == 1) {
            return inRange.get(0);
        }

        return inRange.get((int) (Math.random() * inRange.size()));
    }

    private Product getLowestPriceProduct(BigDecimal availableBalance) {
        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }

        return products.stream()
                .filter(p -> p.getPrice() != null && p.getPrice().compareTo(availableBalance) <= 0)
                .min((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
                .orElse(null);
    }

    /**
     * 从商品列表中选择一个价格接近可用余额的商品（加权随机选择）
     * 价格越接近 availableBalance 的商品被选中的概率越高
     */
    private Product getRandomProduct(BigDecimal availableBalance) {
        List<Product> products = productService.lambdaQuery().list();
        if (products == null || products.isEmpty()) {
            return null;
        }

        // 过滤掉价格超过可用余额的商品
        List<Product> affordable = products.stream()
                .filter(p -> p.getPrice() != null && p.getPrice().compareTo(availableBalance) <= 0)
                .collect(Collectors.toList());

        if (affordable.isEmpty()) {
            return null;
        }

        if (affordable.size() == 1) {
            return affordable.get(0);
        }

        // 按价格与 availableBalance 的距离升序排序
        affordable.sort((p1, p2) -> {
            BigDecimal dist1 = availableBalance.subtract(p1.getPrice()).abs();
            BigDecimal dist2 = availableBalance.subtract(p2.getPrice()).abs();
            return dist1.compareTo(dist2);
        });

        // 只取价格最接近余额的前 5 个商品
        int topK = Math.min(10, affordable.size());
        List<Product> candidates = affordable.subList(0, topK);

        // 反距离加权：距离越近权重越大，weight = 1 / (distance + 1)
        double[] weights = new double[topK];
        double totalWeight = 0;
        for (int i = 0; i < topK; i++) {
            BigDecimal distance = availableBalance.subtract(candidates.get(i).getPrice()).abs();
            weights[i] = 1.0 / (distance.doubleValue() + 1);
            totalWeight += weights[i];
        }

        // 加权随机选择
        double random = Math.random() * totalWeight;
        double cumulative = 0;
        for (int i = 0; i < topK; i++) {
            cumulative += weights[i];
            if (random < cumulative) {
                return candidates.get(i);
            }
        }

        return candidates.get(0);
    }

    /**
     * 连单触发后预创建下一条优化记录（SUBMITTED 状态），
     * 会员下次调用 createOptimization 时通过幂等检查直接返回此记录。
     */
    private void preInsertChainOptimizationRecord(Long memberId, BigDecimal chainTarget, boolean isNegativeChain) {
        // 1. 重新读取会员实体（获取连单更新后的余额和 completedTasks）
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return;
        }

        // 2. 计算商品选择基准余额
        BigDecimal selectionBalance = isNegativeChain ? chainTarget.abs() : chainTarget;
        if (selectionBalance.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        // 3. 选择商品（复用现有逻辑，跳过最低余额验证和任务进度验证）
        Product product;
        BigDecimal productPrice;
        if (isNegativeChain) {
            // 负金额连单：将金额转为正数，用作商品价格，选择最接近的商品用于展示
            product = selectWeightedProduct(memberId, selectionBalance, selectionBalance, 0);
            if (product == null) {
                product = getRandomProduct(selectionBalance);
            }
            productPrice = chainTarget.abs();
        } else if ("test".equals(member.getAccountKind())) {
            product = getTargetedProduct(member, selectionBalance);
            productPrice = product != null ? product.getPrice() : null;
        } else {
            BigDecimal targetPrice = selectionBalance.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            product = selectFormalProduct(memberId, selectionBalance, targetPrice);
            productPrice = product != null ? product.getPrice() : null;
        }
        if (product == null || productPrice == null) {
            return;
        }

        // 4. 计算利润（负金额连单固定 10% 佣金比例）
        BigDecimal commissionRate;
        BigDecimal profit;
        if (isNegativeChain) {
            commissionRate = new BigDecimal("10");
            profit = productPrice.multiply(commissionRate)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            commissionRate = getCommissionRate(member.getVipLevel());
            profit = calculateProfit(member.getVipLevel(), productPrice);
        }

        // 5. 正金额连单：从余额扣除商品价格
        BigDecimal oldBalance = chainTarget;
        BigDecimal newBalance;
        if (!isNegativeChain) {
            LambdaUpdateWrapper<Member> deductUw = new LambdaUpdateWrapper<>();
            deductUw.eq(Member::getId, memberId);
            deductUw.ge(Member::getAvailableBalance, productPrice);
            deductUw.setSql("available_balance = available_balance - " + productPrice.toPlainString());
            deductUw.set(Member::getUpdateAt, LocalDateTime.now(ZONE_SYDNEY));
            if (memberMapper.update(null, deductUw) == 0) {
                log.warn("连单预创建：会员[{}]余额扣除失败，chainTarget[{}]，商品价格[{}]",
                        memberId, chainTarget, productPrice);
                return;
            }
            newBalance = chainTarget.subtract(productPrice);
        } else {
            newBalance = chainTarget;
        }

        // 6. 构建并插入 SUBMITTED 记录
        OptimizationRecord chainRecord = new OptimizationRecord();
        chainRecord.setMemberId(memberId);
        chainRecord.setProductId(product.getId());
        chainRecord.setProductName(product.getProductName());
        chainRecord.setProductPrice(productPrice);
        chainRecord.setProductImage(product.getPreviewImage());
        chainRecord.setProfit(profit);
        chainRecord.setCommissionRate(commissionRate);
        if (isNegativeChain) {
            chainRecord.setRecordType("chain_precreated");
        }
        chainRecord.setStatus(OptimizationStatusEnum.SUBMITTED.getValue());
        chainRecord.setOldBalance(oldBalance);
        chainRecord.setNewBalance(newBalance);
        chainRecord.setSubmitAt(LocalDateTime.now(ZONE_SYDNEY));
        chainRecord.setCreateAt(LocalDateTime.now(ZONE_SYDNEY));
        chainRecord.setUpdateAt(LocalDateTime.now(ZONE_SYDNEY));

        optimizationRecordMapper.insert(chainRecord);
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
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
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
