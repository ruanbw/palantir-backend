package com.palantir.backend.service.impl;

import com.palantir.backend.mapper.LoginLogMapper;
import com.palantir.backend.entity.optimization.OptimizationRecord;
import com.palantir.backend.entity.optimization.OptimizationStatusEnum;
import com.palantir.backend.mapper.OptimizationRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.palantir.backend.converter.MemberConverter;
import com.palantir.backend.entity.common.Page;
import com.palantir.backend.entity.member.Member;
import com.palantir.backend.entity.member.MemberAccountKind;
import com.palantir.backend.entity.member.MemberStatus;
import com.palantir.backend.entity.member.dto.MemberChainDto;
import com.palantir.backend.entity.member.dto.UpdateMemberDto;
import com.palantir.backend.entity.member.vo.MemberDetailVo;
import com.palantir.backend.entity.member.vo.MemberPageVo;
import com.palantir.backend.entity.member.vo.MemberRelationVo;
import com.palantir.backend.entity.product.Product;
import com.palantir.backend.entity.public_config.PublicConfig;
import com.palantir.backend.entity.viplevel.VipLevelEnum;
import com.palantir.backend.entity.viplevel.vo.VipLevelDetailVo;
import com.palantir.backend.entity.user.User;
import com.palantir.backend.entity.member_recharge.MemberRecharge;
import com.palantir.backend.entity.member_recharge.RechargeTypeEnum;
import com.palantir.backend.entity.member_check_in_log.MemberCheckInLog;
import com.palantir.backend.entity.withdrawal.MemberWithdrawal;
import com.palantir.backend.mapper.MemberMapper;
import com.palantir.backend.service.MemberCheckInLogService;
import com.palantir.backend.service.MemberRechargeService;
import com.palantir.backend.service.MemberService;
import com.palantir.backend.service.MemberTaskGroupDailyService;
import com.palantir.backend.service.MemberTaskService;
import com.palantir.backend.service.MemberWithdrawalService;
import com.palantir.backend.service.NetworkAddressService;
import com.palantir.backend.service.ProductService;
import com.palantir.backend.service.PublicConfigService;
import com.palantir.backend.service.UserService;
import com.palantir.backend.entity.network_address.NetworkAddress;
import com.palantir.backend.config.satoken.StpMemberUtil;
import com.palantir.backend.constant.RedisCacheKeys;
import com.palantir.backend.utils.AgentScopeHelper;
import com.palantir.backend.utils.DataMaskingUtil;
import com.palantir.backend.utils.EncryptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Autowired
    private MemberRechargeService memberRechargeService;

    @Autowired
    private MemberWithdrawalService memberWithdrawalService;

    @Autowired
    private MemberCheckInLogService memberCheckInLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private PublicConfigService publicConfigService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private NetworkAddressService networkAddressService;

    @Autowired
    private MemberTaskService memberTaskService;

    @Autowired
    private MemberTaskGroupDailyService memberTaskGroupDailyService;

    @Autowired
    private OptimizationRecordMapper optimizationRecordMapper;

    @Autowired
    private ProductService productService;

    private static final String BACKEND_WITHDRAW_TYPE = "后台扣款";

    private static final String MEMBER_WITHDRAW_TYPE = "用户提现";



    private static final String LEDGER_CURRENCY = "USD";

    private static final String BACKEND_NETWORK_PLACEHOLDER = "后台";

    private static final String BACKEND_ADDRESS_PLACEHOLDER = "-";

    private static final String DEFAULT_TRADE_PASSWORD = "123456";

    @Override
    public Page<MemberPageVo> pageMember(Long current, Long size, String username, String mobile, Long vipLevel,
            String accountKind, String ip) {
        Page<Member> page = new Page<>(current, size);
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(username), "username", username);
        queryWrapper.like(StringUtils.isNotBlank(mobile), "mobile", mobile);
        queryWrapper.eq(vipLevel != null, "vip_level", vipLevel);
        queryWrapper.eq(StringUtils.isNotBlank(accountKind), "account_kind", accountKind);
        queryWrapper.like(StringUtils.isNotBlank(ip), "ip", ip);
        Long agentUserIdFilter = AgentScopeHelper.getAgentUserIdFilter();
        queryWrapper.eq(agentUserIdFilter != null, "agent_user_id", agentUserIdFilter);
        queryWrapper.orderByDesc("create_at");
        Page<Member> result = this.page(page, queryWrapper);
        List<MemberPageVo> records = MemberConverter.INSTANCE.toPageVoList(result.getRecords());

        // 连表查询：对本页会员，按登录日志创建时间取最新一条（每人1条）
        if (records != null && !records.isEmpty()) {
            List<Long> memberIds = records.stream().map(MemberPageVo::getId).collect(Collectors.toList());
            List<com.palantir.backend.entity.login_log.LoginLogEntity> latestLogs = loginLogMapper
                    .selectLatestByMemberIds(memberIds);
            Map<Long, com.palantir.backend.entity.login_log.LoginLogEntity> logMap = latestLogs.stream()
                    .collect(Collectors.toMap(com.palantir.backend.entity.login_log.LoginLogEntity::getMemberId,
                            Function.identity()));

            for (MemberPageVo vo : records) {
                com.palantir.backend.entity.login_log.LoginLogEntity log = logMap.get(vo.getId());
                vo.setLoginLog(log);
            }
        }

        fillAgentUsernamesForPage(records);
        fillVipLevelDetailsForPage(records);
        fillParentMemberInfoForPage(records);
        fillRecentCheckInTimesForPage(records);

        // 代理用户数据脱敏
        if (DataMaskingUtil.shouldMask()) {
            for (MemberPageVo vo : records) {
                vo.setUsername(DataMaskingUtil.maskUsername(vo.getUsername()));
                vo.setMobile(DataMaskingUtil.maskMobile(vo.getMobile()));
            }
        }

        return new Page<>(records, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public Member getAccessibleById(Long id) {
        if (id == null) {
            return null;
        }
        Member member = this.getById(id);
        if (member == null) {
            return null;
        }
        Long agentFilter = AgentScopeHelper.getAgentUserIdFilter();
        if (agentFilter != null && !agentFilter.equals(member.getAgentUserId())) {
            return null;
        }
        return member;
    }

    @Override
    public Member getByUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return null;
        }
        return this.query().eq("username", username).one();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordLogin(Long memberId, String clientIp) {
        if (memberId == null) {
            return;
        }
        UpdateWrapper<Member> uw = new UpdateWrapper<>();
        uw.eq("id", memberId);
        uw.set("last_login_at", LocalDateTime.now());
        if (StringUtils.isNotBlank(clientIp)) {
            uw.set("ip", StringUtils.left(clientIp, 64));
        }
        uw.setSql("update_at = update_at");
        this.update(uw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> checkIn(Long memberId) {
        return checkIn(memberId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> checkIn(Long memberId, LocalDate checkInDate) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }

        LocalDate today = LocalDate.now();
        LocalDate targetDate = (checkInDate == null) ? today : checkInDate;
        if (targetDate.isAfter(today)) {
            return Optional.of("Check-in date cannot be later than today");
        }

        MemberCheckInLog existingLog = memberCheckInLogService.query()
                .eq("member_id", memberId)
                .eq("check_in_date", targetDate)
                .one();

        if (existingLog != null) {
            memberCheckInLogService.removeById(existingLog.getId());

            MemberCheckInLog latestLog = memberCheckInLogService.query()
                    .eq("member_id", memberId)
                    .orderByDesc("check_in_at")
                    .last("limit 1")
                    .one();

            LambdaUpdateWrapper<Member> checkInUw = new LambdaUpdateWrapper<>();
            checkInUw.eq(Member::getId, memberId);
            checkInUw.set(Member::getCheckInAt, latestLog != null ? latestLog.getCheckInAt() : null);
            checkInUw.set(Member::getUpdateAt, LocalDateTime.now());
            this.update(checkInUw);
            return Optional.of("CANCELLED");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkInAt = (checkInDate == null) ? now : targetDate.atStartOfDay();

        MemberCheckInLog log = new MemberCheckInLog();
        log.setMemberId(memberId);
        log.setCheckInDate(targetDate);
        log.setCheckInAt(checkInAt);
        log.setSource("admin");
        log.setRemark(null);
        log.setCreateAt(now);
        log.setUpdateAt(now);

        try {
            if (!memberCheckInLogService.save(log)) {
                return Optional.of("Check-in failed");
            }
        } catch (DuplicateKeyException ignore) {
            return Optional.of("Already checked in for this date");
        }

        Member patch = new Member();
        patch.setId(memberId);
        patch.setCheckInAt(checkInAt);
        return this.updateById(patch) ? Optional.empty() : Optional.of("Check-in failed");
    }

    @Override
    public boolean isUsernameOccupiedByOther(Long excludeId, String username) {
        if (StringUtils.isBlank(username)) {
            return false;
        }
        return this.query().eq("username", username).ne(excludeId != null, "id", excludeId).one() != null;
    }

    @Override
    public boolean isMobileOccupiedByOther(Long excludeId, String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return false;
        }
        return this.query().eq("mobile", mobile).ne(excludeId != null, "id", excludeId).one() != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member createMember(Member member, boolean requireInviter) {
        if (member == null || isUsernameOccupiedByOther(null, member.getUsername())
                || isMobileOccupiedByOther(null, member.getMobile())) {
            return null;
        }
        if (StringUtils.isBlank(member.getMobile())) {
            member.setMobile(null);
        }

        if (StringUtils.isNotBlank(member.getAccountKind()) && !MemberAccountKind.isValid(member.getAccountKind())) {
            return null;
        }

        registerBefore(member);
        applyDefaultsForCreate(member, requireInviter);

        // 获取注册赠送金额（需要在save之前获取，因为applyDefaultsForCreate已设置）
        BigDecimal giftAmount = member.getAvailableBalance();
        boolean hasGift = giftAmount != null && giftAmount.compareTo(BigDecimal.ZERO) > 0;
        if (hasGift) {
            // 临时重置为0，等save成功后再处理
            member.setAvailableBalance(BigDecimal.ZERO);
        }

        if (!this.save(member)) {
            return null;
        }

        // 如果有注册赠送，创建充值记录并更新余额
        if (hasGift) {
            createRegisterGiftRecharge(member, giftAmount);
            member.setAvailableBalance(giftAmount);
        }

        return member;
    }

    /**
     * 创建注册赠送充值记录
     */
    private void createRegisterGiftRecharge(Member member, BigDecimal amount) {
        LocalDateTime now = LocalDateTime.now();
        MemberRecharge recharge = new MemberRecharge();
        recharge.setMemberId(member.getId());
        recharge.setMemberUsername(member.getUsername());
        recharge.setContact(member.getMobile());
        recharge.setAmount(amount);
        recharge.setCurrency(LEDGER_CURRENCY);
        recharge.setRechargeType(RechargeTypeEnum.REGISTER_REWARD.getValue());
        recharge.setRechargeAt(now);
        recharge.setCreateAt(now);
        recharge.setUpdateAt(now);
        if (member.getAgentUserId() != null) {
            User agent = userService.findUser(member.getAgentUserId());
            if (agent != null) {
                recharge.setAgentUsername(agent.getUsername());
            }
        }
        memberRechargeService.save(recharge);

        BigDecimal currentAvail = member.getAvailableBalance() != null ? member.getAvailableBalance() : BigDecimal.ZERO;
        BigDecimal chainFrozen = member.getChainFrozenAmount() != null ? member.getChainFrozenAmount() : BigDecimal.ZERO;
        boolean isNegativeChain = currentAvail.compareTo(BigDecimal.ZERO) < 0
                && chainFrozen.compareTo(BigDecimal.ZERO) > 0;

        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, member.getId());
        if (isNegativeChain) {
            boolean shouldUnfreeze = currentAvail.add(amount).compareTo(BigDecimal.ZERO) >= 0;
            if (shouldUnfreeze) {
                uw.setSql("available_balance = available_balance + chain_frozen_amount + " + amount.multiply(BigDecimal.valueOf(2)).toPlainString());
                uw.setSql("frozen_amount = frozen_amount - chain_frozen_amount");
                uw.set(Member::getChainFrozenAmount, BigDecimal.ZERO);
            } else {
                uw.setSql("available_balance = available_balance + " + amount.toPlainString());
                uw.setSql("frozen_amount = frozen_amount + " + amount.toPlainString());
                uw.setSql("chain_frozen_amount = chain_frozen_amount + " + amount.toPlainString());
            }
        } else {
            uw.setSql("available_balance = available_balance + " + amount.toPlainString());
        }
        uw.set(Member::getUpdateAt, now);
        this.update(uw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMember(UpdateMemberDto dto) {
        if (dto == null || dto.getId() == null) {
            return false;
        }
        Member existing = this.getById(dto.getId());
        if (existing == null) {
            return false;
        }

        // 处理归属代理账号；传空字符串或无效账号则清空代理
        if (dto.getAgentUsername() != null) {
            if (StringUtils.isBlank(dto.getAgentUsername())) {
                existing.setAgentUserId(null);
            } else {
                User agent = userService.getUserByUserName(StringUtils.trim(dto.getAgentUsername()));
                if (agent != null && userService.isValidAgentUserId(agent.getId())) {
                    existing.setAgentUserId(agent.getId());
                } else {
                    existing.setAgentUserId(null);
                }
            }
        }

        if (StringUtils.isNotBlank(dto.getPassword())) {
            existing.setPassword(dto.getPassword());
            registerBefore(existing);
        }

        if (StringUtils.isNotBlank(dto.getTradePassword())) {
            existing.setTradePassword(dto.getTradePassword());
            registerBefore(existing);
        }

        if (dto.getReputation() != null) {
            existing.setReputation(dto.getReputation());
        }

        if (dto.getVipLevel() != null) {
            existing.setVipLevel(dto.getVipLevel());
        }

         if (dto.getWithdrawNetwork() != null) {
             existing.setWithdrawNetwork(dto.getWithdrawNetwork().trim());
         }
         if (dto.getWithdrawCurrency() != null) {
             existing.setWithdrawCurrency(dto.getWithdrawCurrency().trim());
         }
         if (dto.getWithdrawAddress() != null) {
             existing.setWithdrawAddress(dto.getWithdrawAddress().trim());
         }

        existing.setUpdateAt(LocalDateTime.now());
        return this.updateById(existing);
    }

    private void registerBefore(Member member) {
        if (member == null) {
            return;
        }
        if (StringUtils.isNotBlank(member.getPassword())) {
            member.setPassword(EncryptionUtil.encryptToSalt(member.getPassword()));
        }
        if (StringUtils.isNotBlank(member.getTradePassword())) {
            member.setTradePassword(EncryptionUtil.encryptToSalt(member.getTradePassword()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> changeTradePassword(Long memberId, String oldTradePassword, String newTradePassword) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        if (StringUtils.isBlank(newTradePassword)) {
            return Optional.of("New password cannot be empty");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }
        // 未设置过交易密码：允许直接设置新密码（不校验旧密码）
        if (StringUtils.isNotBlank(member.getTradePassword())) {
            if (StringUtils.isBlank(oldTradePassword)) {
                return Optional.of("Old password cannot be empty");
            }
            if (oldTradePassword.equals(newTradePassword)) {
                return Optional.of("New password cannot be the same as the old password");
            }
            boolean ok = EncryptionUtil.checkToSalt(oldTradePassword, member.getTradePassword());
            if (!ok) {
                return Optional.of("Incorrect old trade password");
            }
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setTradePassword(EncryptionUtil.encryptToSalt(newTradePassword));
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> changeLoginPassword(Long memberId, String oldPassword, String newPassword) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        if (StringUtils.isBlank(oldPassword) || StringUtils.isBlank(newPassword)) {
            return Optional.of("Old password and new password cannot be empty");
        }
        if (oldPassword.equals(newPassword)) {
            return Optional.of("New password cannot be the same as the old password");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }
        if (StringUtils.isBlank(member.getPassword())) {
            return Optional.of("Login password not set");
        }
        boolean ok = EncryptionUtil.checkToSalt(oldPassword, member.getPassword());
        if (!ok) {
            return Optional.of("Incorrect old login password");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setPassword(EncryptionUtil.encryptToSalt(newPassword));
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> memberUpdateWithdrawConfig(Long memberId, String withdrawNetwork, String withdrawCurrency, String withdrawAddress) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        String network = StringUtils.trimToEmpty(withdrawNetwork);
        String currency = StringUtils.trimToEmpty(withdrawCurrency);
        String address = StringUtils.trimToEmpty(withdrawAddress);
        if (network.isEmpty() || currency.isEmpty() || address.isEmpty()) {
            return Optional.of("提现网络、币种和地址不能为空");
        }
        if (StringUtils.containsWhitespace(address)) {
            return Optional.of("提现地址格式不正确");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setWithdrawNetwork(StringUtils.left(network, 64));
        patch.setWithdrawCurrency(StringUtils.left(currency, 32));
        patch.setWithdrawAddress(StringUtils.left(address, 128));
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateRechargeAddress(Long memberId, String rechargeNetwork,
            String rechargeAddress) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        if (StringUtils.isBlank(rechargeNetwork) || StringUtils.isBlank(rechargeAddress)) {
            return Optional.of("Recharge network and address cannot be empty");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setRechargeNetwork(rechargeNetwork.trim());
        patch.setRechargeAddress(rechargeAddress.trim());
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> memberWithdraw(Long memberId, BigDecimal amount, String tradePassword) {
        if (memberId == null || amount == null || StringUtils.isBlank(tradePassword)) {
            return Optional.of("Invalid parameters");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("Withdrawal amount must be greater than 0");
        }

        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }
        if (Boolean.TRUE.equals(member.getWithdrawForbidden())) {
            return Optional.of("Withdrawal is temporarily unavailable, please contact customer service");
        }
        if (!isWithdrawGrabShiftOn()) {
            return Optional.of("Withdrawal is temporarily unavailable, please contact customer service");
        }
        if (StringUtils.isBlank(member.getTradePassword())) {
            return Optional.of("Trade password not set");
        }
        if (!EncryptionUtil.checkToSalt(tradePassword, member.getTradePassword())) {
            return Optional.of("Incorrect trade password");
        }
        if (StringUtils.isBlank(member.getWithdrawNetwork()) || StringUtils.isBlank(member.getWithdrawCurrency())
                || StringUtils.isBlank(member.getWithdrawAddress())) {
            return Optional.of("Please set withdrawal network, currency and address first");
        }

        // 1. 信誉分判断：信誉分不足100不能提现
        Integer reputation = member.getReputation();
        if (reputation == null || reputation < 100) {
            return Optional.of("Your credit score is below 100, and withdrawal is not available");
        }

        // 2. 每日任务组完成数判断
        PublicConfig config = publicConfigService.get();
        long withdrawDailyTaskGroupMin =
                config != null && config.getWithdrawDailyTaskGroupMin() != null
                        ? config.getWithdrawDailyTaskGroupMin()
                        : 0L;

        if (withdrawDailyTaskGroupMin > 0) {
            LocalDate today = LocalDate.now(BUSINESS_ZONE);
            int todayCompletedGroups = memberTaskGroupDailyService.getCompletedGroups(memberId, today);

            if (todayCompletedGroups < withdrawDailyTaskGroupMin) {
                return Optional.of(
                        "Please complete at least "
                                + withdrawDailyTaskGroupMin
                                + " task groups today before withdrawal. Current completed: "
                                + todayCompletedGroups
                );
            }
        }

        // 3. 最低提现金额判断（使用公共配置中的 minWithdrawAmount）
        BigDecimal minWithdrawAmount = (config != null)
                ? BigDecimal.valueOf(config.getMinWithdrawAmount()) : BigDecimal.ZERO;
        if (amount.compareTo(minWithdrawAmount) < 0) {
            return Optional.of("Withdrawal amount cannot be less than the minimum: " + minWithdrawAmount + " USD");
        }

        // 4. VIP等级最大提现额度判断
        Long vipLevel = member.getVipLevel();
        VipLevelEnum vipLevelEnum = VipLevelEnum.getById(vipLevel);
        if (vipLevelEnum != null && config != null) {
            String tier = vipLevelEnum.getTier();
            long maxWithdrawAmount = config.getMaxWithdrawAmountByTier(tier);
            if (maxWithdrawAmount > 0) {
                BigDecimal currentWithdrawal = member.getWithdrawalAmount() == null
                        ? BigDecimal.ZERO : member.getWithdrawalAmount();
                BigDecimal totalAfterWithdraw = currentWithdrawal.add(amount);
                if (totalAfterWithdraw.compareTo(BigDecimal.valueOf(maxWithdrawAmount)) > 0) {
                    return Optional.of("Cumulative withdrawal amount has reached the tier limit: " + maxWithdrawAmount + " USD");
                }
            }
        }

        BigDecimal availBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        if (availBalance.compareTo(amount) < 0) {
            return Optional.of("Insufficient available balance");
        }

        LocalDateTime now = LocalDateTime.now();
        MemberWithdrawal withdrawal = new MemberWithdrawal();
        withdrawal.setMemberId(memberId);
        withdrawal.setMemberUsername(member.getUsername());
        withdrawal.setContact(member.getMobile());
        withdrawal.setWithdrawNetwork(StringUtils.trim(member.getWithdrawNetwork()));
        withdrawal.setWithdrawCurrency(StringUtils.trim(member.getWithdrawCurrency()));
        withdrawal.setWithdrawAddress(StringUtils.trim(member.getWithdrawAddress()));
        withdrawal.setAmount(amount);
        withdrawal.setWithdrawType(MEMBER_WITHDRAW_TYPE);
        withdrawal.setStatus("pending");
        withdrawal.setWithdrawAt(now);
        withdrawal.setCreateAt(now);
        withdrawal.setUpdateAt(now);
        if (member.getAgentUserId() != null) {
            User agent = userService.findUser(member.getAgentUserId());
            if (agent != null) {
                withdrawal.setAgentUsername(agent.getUsername());
            }
        }
        if (!memberWithdrawalService.save(withdrawal)) {
            return Optional.of("Failed to save withdrawal record");
        }

        // 提现只从 availableBalance 扣除到 frozenAmount
        BigDecimal balanceToDeduct = amount;
        withdrawal.setCommissionDeducted(BigDecimal.ZERO);
        withdrawal.setDownlineCommissionDeducted(BigDecimal.ZERO);
        withdrawal.setBalanceDeducted(balanceToDeduct);
        if (!memberWithdrawalService.updateById(withdrawal)) {
            return Optional.of("Failed to update withdrawal deduction details");
        }

        LambdaUpdateWrapper<Member> withdrawUw = new LambdaUpdateWrapper<>();
        withdrawUw.eq(Member::getId, memberId);
        withdrawUw.ge(Member::getAvailableBalance, balanceToDeduct);
        withdrawUw.setSql("available_balance = available_balance - " + balanceToDeduct.toPlainString());
        withdrawUw.setSql("frozen_amount = frozen_amount + " + amount.toPlainString());
        withdrawUw.set(Member::getUpdateAt, now);
        if (!this.update(withdrawUw)) {
            return Optional.of("Insufficient available balance or update failed, please try again");
        }
        return Optional.empty();
    }

    /**
     * 创建会员前应用默认值
     * @param member 会员
     * @param requireInviter 前台注册还是后台创建 true:前台注册 false:后台创建
     */
    private void applyDefaultsForCreate(Member member, boolean requireInviter) {
        if (member.getVipLevel() == null) {
            member.setVipLevel(VipLevelEnum.getDefault().getId());
        }
        if (StringUtils.isBlank(member.getTradePassword())) {
            member.setTradePassword(EncryptionUtil.encryptToSalt(DEFAULT_TRADE_PASSWORD));
        }

        // 获取公共配置
        PublicConfig config = publicConfigService.get();

        // 注册赠送余额（从配置读取）
        BigDecimal registerGift = (config != null && config.getRegisterGift() != null)
                ? config.getRegisterGift() : BigDecimal.ZERO;
        member.setAvailableBalance(registerGift);

        if (member.getFrozenAmount() == null) {
            member.setFrozenAmount(BigDecimal.ZERO);
        }
        member.setChainFrozenAmount(BigDecimal.ZERO);
        member.setTaskCommission(BigDecimal.ZERO);
        member.setDownlineCommission(BigDecimal.ZERO);
        member.setDepositAmount(BigDecimal.ZERO);
        member.setNumberDeposits(0);
        member.setWithdrawalAmount(BigDecimal.ZERO);
        member.setNumberWithdrawals(0);
        if (member.getReputation() == null) {
            member.setReputation(100);
        }
        if (member.getCompletedTasks() == null) {
            member.setCompletedTasks(0);
        }
        if (member.getCompletedTaskGroups() == null) {
            member.setCompletedTaskGroups(0);
        }
        if (member.getComboCount() == null) {
            member.setComboCount(0);
        }

        // 前台注册和后台创建都默认允许直接登录
        member.setStatus(MemberStatus.normal.getValue());

        if (StringUtils.isBlank(member.getAccountKind())) {
            member.setAccountKind(MemberAccountKind.formal.getValue());
        }
        if (member.getWithdrawForbidden() == null) {
            member.setWithdrawForbidden(Boolean.FALSE);
        }

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> toggleLoginAllowed(Long memberId) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        String s = existing.getStatus();
        if (!MemberStatus.normal.getValue().equals(s) && !MemberStatus.pending.getValue().equals(s)) {
            return Optional.of("Member status abnormal, cannot toggle");
        }
        String next = MemberStatus.normal.getValue().equals(s)
                ? MemberStatus.pending.getValue()
                : MemberStatus.normal.getValue();
        Member patch = new Member();
        patch.setId(memberId);
        patch.setStatus(next);
        patch.setUpdateAt(LocalDateTime.now());
        if (!this.updateById(patch)) {
            return Optional.of("Update failed");
        }
        if (MemberStatus.pending.getValue().equals(next)) {
            StpMemberUtil.STP_MEMBER.kickout(memberId);
        }
        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> toggleWithdrawForbidden(Long memberId) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        boolean forbidden = Boolean.TRUE.equals(existing.getWithdrawForbidden());
        Member patch = new Member();
        patch.setId(memberId);
        patch.setWithdrawForbidden(!forbidden);
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    public Optional<String> toggleTaskForbidden(Long memberId) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        boolean forbidden = Boolean.TRUE.equals(existing.getTaskForbidden());
        Member patch = new Member();
        patch.setId(memberId);
        patch.setTaskForbidden(!forbidden);
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startWithdrawGrabShift() {
        // 上班时清空所有会员的充值地址
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.set(Member::getRechargeNetwork, null);
        uw.set(Member::getRechargeAddress, null);
        uw.set(Member::getUpdateAt, now);
        baseMapper.update(null, uw);
        // 设置上班标记
        stringRedisTemplate.opsForValue().set(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON, Boolean.TRUE.toString());
    }

    @Override
    public int endWithdrawGrabShift() {
        stringRedisTemplate.opsForValue().set(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON, Boolean.FALSE.toString());
        return 0;
    }

    @Override
    public boolean isWithdrawGrabShiftOn() {
        String v = stringRedisTemplate.opsForValue().get(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON);
        return Boolean.parseBoolean(v);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminGiftBalance(Long memberId, BigDecimal amount) {
        if (memberId == null || amount == null) {
            return Optional.of("Invalid parameters");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("Gift amount must be positive");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }
        return applyBackendRechargeIncrease(member, amount, RechargeTypeEnum.REWARD);
    }

    /**
     * 后台增加可用余额并写入充值记录（正数）
     */
    private Optional<String> applyBackendRechargeIncrease(Member member, BigDecimal delta, RechargeTypeEnum rechargeType) {
        Long memberId = member.getId();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Australia/Sydney"));
        MemberRecharge recharge = new MemberRecharge();
        recharge.setMemberId(memberId);
        recharge.setMemberUsername(member.getUsername());
        recharge.setContact(member.getMobile());
        recharge.setAmount(delta);
        recharge.setCurrency(LEDGER_CURRENCY);
        recharge.setRechargeType(rechargeType.getValue());
        recharge.setRechargeAt(now);
        recharge.setCreateAt(now);
        recharge.setUpdateAt(now);
        if (member.getAgentUserId() != null) {
            User agent = userService.findUser(member.getAgentUserId());
            if (agent != null) {
                recharge.setAgentUsername(agent.getUsername());
            }
        }
        if (!memberRechargeService.save(recharge)) {
            return Optional.of("Failed to save recharge record");
        }

        BigDecimal currentAvail = member.getAvailableBalance() != null ? member.getAvailableBalance() : BigDecimal.ZERO;
        BigDecimal chainFrozen = member.getChainFrozenAmount() != null ? member.getChainFrozenAmount() : BigDecimal.ZERO;
        boolean isNegativeChain = currentAvail.compareTo(BigDecimal.ZERO) < 0
                && chainFrozen.compareTo(BigDecimal.ZERO) > 0;

        LambdaUpdateWrapper<Member> rechargeUw = new LambdaUpdateWrapper<>();
        rechargeUw.eq(Member::getId, memberId);
        boolean shouldUnfreeze = isNegativeChain && currentAvail.add(delta).compareTo(BigDecimal.ZERO) >= 0;
        if (isNegativeChain) {
            if (shouldUnfreeze) {
                rechargeUw.setSql("available_balance = available_balance + chain_frozen_amount + " + delta.multiply(BigDecimal.valueOf(2)).toPlainString());
                rechargeUw.setSql("frozen_amount = frozen_amount - chain_frozen_amount");
                rechargeUw.set(Member::getChainFrozenAmount, BigDecimal.ZERO);
            } else {
                rechargeUw.setSql("available_balance = available_balance + " + delta.toPlainString());
                rechargeUw.setSql("frozen_amount = frozen_amount + " + delta.toPlainString());
                rechargeUw.setSql("chain_frozen_amount = chain_frozen_amount + " + delta.toPlainString());
            }
        } else {
            rechargeUw.setSql("available_balance = available_balance + " + delta.toPlainString());
        }
        rechargeUw.setSql("deposit_amount = deposit_amount + " + delta.toPlainString());
        rechargeUw.setSql("number_deposits = number_deposits + 1");
        rechargeUw.set(Member::getUpdateAt, now);
        if (!this.update(rechargeUw)) {
            return Optional.of("Failed to update member balance");
        }

        // 充值解冻后自动完成连单优化记录：将未提交记录改为已完成，累加利润到任务佣金和可用余额
        if (shouldUnfreeze) {
            OptimizationRecord pendingRecord = optimizationRecordMapper.getLatestSubmittedByMemberId(memberId);
            if (pendingRecord != null && "chain_precreated".equals(pendingRecord.getRecordType())) {
                BigDecimal recordProfit = pendingRecord.getProfit();
                if (recordProfit != null && recordProfit.compareTo(BigDecimal.ZERO) > 0) {
                    LambdaUpdateWrapper<Member> profitUw = new LambdaUpdateWrapper<>();
                    profitUw.eq(Member::getId, memberId);
                    profitUw.setSql("task_commission = task_commission + " + recordProfit.toPlainString());
                    profitUw.setSql("available_balance = available_balance + " + recordProfit.toPlainString());
                    profitUw.set(Member::getUpdateAt, now);
                    this.update(profitUw);

                    // 上级下级佣金
                    if (member.getParentMemberId() != null) {
                        PublicConfig config = publicConfigService.get();
                        BigDecimal commissionPercent = config != null ? config.getParentRebatePercent() : null;
                        if (commissionPercent != null && commissionPercent.compareTo(BigDecimal.ZERO) > 0) {
                            BigDecimal commission = recordProfit.multiply(commissionPercent)
                                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                            if (commission.compareTo(BigDecimal.ZERO) > 0) {
                                LambdaUpdateWrapper<Member> parentUw = new LambdaUpdateWrapper<>();
                                parentUw.eq(Member::getId, member.getParentMemberId());
                                parentUw.setSql("downline_commission = downline_commission + " + commission.toPlainString());
                                parentUw.setSql("available_balance = available_balance + " + commission.toPlainString());
                                parentUw.set(Member::getUpdateAt, now);
                                this.update(parentUw);
                            }
                        }
                    }
                }

                // 将优化记录状态改为已完成
                LambdaUpdateWrapper<OptimizationRecord> recordUw = new LambdaUpdateWrapper<>();
                recordUw.eq(OptimizationRecord::getId, pendingRecord.getId());
                recordUw.set(OptimizationRecord::getStatus, OptimizationStatusEnum.COMPLETED.getValue());
                recordUw.set(OptimizationRecord::getCompleteAt, now);
                recordUw.set(OptimizationRecord::getUpdateAt, now);
                optimizationRecordMapper.update(null, recordUw);

                // 任务进度+1
                memberTaskService.updateTaskProgress(memberId, 1);

                log.info("充值解冻自动完成连单优化记录：会员[{}]，记录ID[{}]，利润[{}]", memberId, pendingRecord.getId(), recordProfit);
            }
        }

        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminAdjustBalance(Long memberId, BigDecimal signedAmount) {
        if (memberId == null || signedAmount == null) {
            return Optional.of("Invalid parameters");
        }
        if (signedAmount.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.of("Adjustment amount cannot be 0");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("Member not found");
        }

        if (signedAmount.compareTo(BigDecimal.ZERO) > 0) {
            return applyBackendRechargeIncrease(member, signedAmount, RechargeTypeEnum.RECHARGE);
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Australia/Sydney"));
        BigDecimal deduct = signedAmount.abs();
        BigDecimal availBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        if (availBalance.compareTo(deduct) < 0) {
            return Optional.of("Insufficient available balance");
        }

        MemberWithdrawal withdrawal = new MemberWithdrawal();
        withdrawal.setMemberId(memberId);
        withdrawal.setMemberUsername(member.getUsername());
        withdrawal.setContact(member.getMobile());
        withdrawal.setWithdrawNetwork(BACKEND_NETWORK_PLACEHOLDER);
        withdrawal.setWithdrawCurrency(LEDGER_CURRENCY);
        withdrawal.setWithdrawAddress(BACKEND_ADDRESS_PLACEHOLDER);
        withdrawal.setAmount(deduct);
        withdrawal.setWithdrawType(BACKEND_WITHDRAW_TYPE);
        withdrawal.setStatus("approved");
        withdrawal.setWithdrawAt(now);
        withdrawal.setCreateAt(now);
        withdrawal.setUpdateAt(now);
        if (!memberWithdrawalService.save(withdrawal)) {
            return Optional.of("Failed to save withdrawal record");
        }

        // 后台扣款只从 availableBalance 扣除
        BigDecimal balanceToDeduct = deduct;
        withdrawal.setCommissionDeducted(BigDecimal.ZERO);
        withdrawal.setDownlineCommissionDeducted(BigDecimal.ZERO);
        withdrawal.setBalanceDeducted(balanceToDeduct);
        if (!memberWithdrawalService.updateById(withdrawal)) {
            return Optional.of("Failed to update withdrawal deduction details");
        }

        LambdaUpdateWrapper<Member> withdrawUw = new LambdaUpdateWrapper<>();
        withdrawUw.eq(Member::getId, memberId);
        withdrawUw.ge(Member::getAvailableBalance, balanceToDeduct);
        withdrawUw.setSql("available_balance = available_balance - " + balanceToDeduct.toPlainString());
        withdrawUw.setSql("withdrawal_amount = withdrawal_amount + " + deduct.toPlainString());
        withdrawUw.setSql("number_withdrawals = number_withdrawals + 1");
        withdrawUw.set(Member::getUpdateAt, now);
        if (!this.update(withdrawUw)) {
            return Optional.of("Insufficient available balance or update failed, please try again");
        }
        return Optional.empty();
    }

    @Override
    public void fillAgentUsername(MemberDetailVo vo) {
        if (vo == null || vo.getAgentUserId() == null) {
            return;
        }
        User u = userService.findUser(vo.getAgentUserId());
        if (u != null) {
            vo.setAgentUsername(u.getUsername());
        }
    }

    @Override
    public void fillParentMemberInfo(MemberDetailVo vo) {
        if (vo == null || vo.getParentMemberId() == null) {
            return;
        }
        Member parent = this.getById(vo.getParentMemberId());
        if (parent != null) {
            vo.setParentMemberUsername(parent.getUsername());
        }
    }

    @Override
    public void fillTotalProfit(MemberDetailVo vo) {
        if (vo == null || vo.getId() == null) {
            return;
        }
        BigDecimal totalProfit = optimizationRecordMapper.sumTotalProfitByMemberId(vo.getId());
        vo.setTotalProfit(totalProfit != null ? totalProfit.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
    }

    @Override
    public void fillVipLevelDetail(MemberDetailVo vo) {
        if (vo == null) {
            return;
        }
        String tier = null;
        if (vo.getVipLevel() != null) {
            VipLevelEnum level = VipLevelEnum.getById(vo.getVipLevel());
            if (level != null) {
                vo.setVipLevelDetail(convertToDetailVo(level));
                tier = level.getTier();
            }
        }
        // 无论 vipLevel 是否存在，始终写入任务进度默认值
        fillTaskProgressForDetail(vo, tier);
    }

    @Override
    public void fillTaskProgress(MemberDetailVo vo) {
        if (vo == null) {
            return;
        }
        String tier = (vo.getVipLevelDetail() != null) ? vo.getVipLevelDetail().getTier() : null;
        fillTaskProgressForDetail(vo, tier);
    }

    private void fillTaskProgressForDetail(MemberDetailVo vo, String tier) {
        PublicConfig config = publicConfigService.get();
        long total = (config != null && tier != null) ? config.getTaskByTier(tier) : 0L;
        vo.setTotalTasks(total);
        int completed = (vo.getCompletedTasks() != null) ? vo.getCompletedTasks() : 0;
        if (total > 0) {
            BigDecimal pct = BigDecimal.valueOf(completed)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            vo.setTaskProgressPercent(pct.toPlainString());
        } else {
            vo.setTaskProgressPercent("0.00");
        }
    }

    private void fillAgentUsernamesForPage(List<MemberPageVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> ids = new HashSet<>();
        for (MemberPageVo vo : records) {
            if (vo.getAgentUserId() != null) {
                ids.add(vo.getAgentUserId());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, User> userMap = userService.listByIds(ids).stream().collect(Collectors.toMap(User::getId, u -> u));
        for (MemberPageVo vo : records) {
            if (vo.getAgentUserId() == null) {
                continue;
            }
            User u = userMap.get(vo.getAgentUserId());
            if (u != null) {
                vo.setAgentUsername(u.getUsername());
            }
        }
    }

    /**
     * 为分页列表填充上级会员信息
     */
    private void fillParentMemberInfoForPage(List<MemberPageVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> parentIds = new HashSet<>();
        for (MemberPageVo vo : records) {
            if (vo.getParentMemberId() != null) {
                parentIds.add(vo.getParentMemberId());
            }
        }
        if (parentIds.isEmpty()) {
            return;
        }
        Map<Long, Member> memberMap = this.listByIds(parentIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> m));
        for (MemberPageVo vo : records) {
            if (vo.getParentMemberId() == null) {
                continue;
            }
            Member parent = memberMap.get(vo.getParentMemberId());
            if (parent != null) {
                vo.setParentMemberUsername(parent.getUsername());
            }
        }
    }

    /**
     * 为分页列表填充最近5个签到时间
     */
    private void fillRecentCheckInTimesForPage(List<MemberPageVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        List<Long> memberIds = records.stream().map(MemberPageVo::getId).collect(Collectors.toList());
        List<MemberCheckInLog> logs = memberCheckInLogService.query()
                .in("member_id", memberIds)
                .orderByDesc("check_in_at")
                .list();
        Map<Long, List<LocalDateTime>> checkInMap = new HashMap<>();
        for (MemberCheckInLog log : logs) {
            checkInMap.computeIfAbsent(log.getMemberId(), k -> new ArrayList<>()).add(log.getCheckInAt());
        }
        for (MemberPageVo vo : records) {
            List<LocalDateTime> times = checkInMap.getOrDefault(vo.getId(), new ArrayList<>());
            vo.setRecentCheckInTimes(times.stream().limit(5).collect(Collectors.toList()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateChain(Long memberId, MemberChainDto dto) {
        if (memberId == null || dto == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setChain1(dto.getChain1());
        patch.setChain1Amount(dto.getChain1Amount());
        patch.setChain2(dto.getChain2());
        patch.setChain2Amount(dto.getChain2Amount());
        patch.setChain3(dto.getChain3());
        patch.setChain3Amount(dto.getChain3Amount());
        patch.setChainVersion(dto.getChainVersion());
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateComboCount(Long memberId, Integer comboCount) {
        if (memberId == null || comboCount == null || comboCount < 0) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setComboCount(comboCount);
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("Update failed");
    }

    private boolean hasActiveChain(Member member) {
        return (member.getChain1() != null && !member.getChain1().isBlank())
                || (member.getChain2() != null && !member.getChain2().isBlank())
                || (member.getChain3() != null && !member.getChain3().isBlank());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminCancelChain(Long memberId) {
        if (memberId == null) {
            return Optional.of("Invalid parameters");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("Member not found");
        }
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, memberId);
        uw.set(Member::getChain1, null);
        uw.set(Member::getChain1Amount, null);
        uw.set(Member::getChain2, null);
        uw.set(Member::getChain2Amount, null);
        uw.set(Member::getChain3, null);
        uw.set(Member::getChain3Amount, null);
        uw.set(Member::getComboCount, 0);
        uw.set(Member::getChainVersion, null);

        BigDecimal chainFrozen = existing.getChainFrozenAmount() != null ? existing.getChainFrozenAmount() : BigDecimal.ZERO;
        if (chainFrozen.compareTo(BigDecimal.ZERO) > 0) {
            uw.setSql("available_balance = available_balance + chain_frozen_amount");
            uw.setSql("frozen_amount = frozen_amount - chain_frozen_amount");
            uw.set(Member::getChainFrozenAmount, BigDecimal.ZERO);
        }

        uw.set(Member::getUpdateAt, LocalDateTime.now());
        return this.update(uw) ? Optional.empty() : Optional.of("Cancellation failed");
    }

    private void fillVipLevelDetailsForPage(List<MemberPageVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        PublicConfig config = publicConfigService.get();

        for (MemberPageVo vo : records) {
            if (vo.getVipLevel() == null) {
                vo.setTotalTasks(0L);
                vo.setTaskProgressPercent("0.00");
                continue;
            }
            VipLevelEnum level = VipLevelEnum.getById(vo.getVipLevel());
            if (level != null) {
                vo.setVipLevelDetail(convertToDetailVo(level));
            }
            String tier = (level != null) ? level.getTier() : null;
            long total = (config != null && tier != null) ? config.getTaskByTier(tier) : 0L;
            vo.setTotalTasks(total);
            int completed = (vo.getCompletedTasks() != null) ? vo.getCompletedTasks() : 0;
            if (total > 0) {
                BigDecimal pct = BigDecimal.valueOf(completed)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
                vo.setTaskProgressPercent(pct.toPlainString());
            } else {
                vo.setTaskProgressPercent("0.00");
            }
        }
    }

    /**
     * 将VIP等级枚举转换为详情VO
     */
    private VipLevelDetailVo convertToDetailVo(VipLevelEnum level) {
        if (level == null) {
            return null;
        }
        VipLevelDetailVo vo = new VipLevelDetailVo();
        vo.setId(level.getId());
        vo.setLevelLabel(level.getLevelLabel());
        vo.setRemark(level.getRemark());
        vo.setTier(level.getTier());
        return vo;
    }

    @Override
    public List<MemberRelationVo> getMemberRelations(Long memberId) {
        if (memberId == null) {
            return new ArrayList<>();
        }

        Member currentMember = this.getById(memberId);
        if (currentMember == null) {
            return new ArrayList<>();
        }

        List<MemberRelationVo> result = new ArrayList<>();

        // 1. 先查询下级列表（只查一次）
        List<Member> children = this.query().eq("parent_member_id", memberId).list();

        // 2. 添加上级会员（如果有）
        if (currentMember.getParentMemberId() != null) {
            Member parent = this.getById(currentMember.getParentMemberId());
            if (parent != null) {
                MemberRelationVo parentVo = convertToRelationVo(parent, "parent");
                result.add(parentVo);
            }
        }

        // 3. 添加直接下级
        for (Member child : children) {
            MemberRelationVo childVo = convertToRelationVo(child, "child");
            result.add(childVo);
        }

        return result;
    }

    /**
     * 将会员转换为关系VO
     */
    private MemberRelationVo convertToRelationVo(Member member, String relationType) {
        if (member == null) {
            return null;
        }

        MemberRelationVo vo = new MemberRelationVo();
        vo.setUsername(member.getUsername());
        vo.setAvailableBalance(member.getAvailableBalance());
        vo.setCreateAt(member.getCreateAt());

        // 设置关系类型
        vo.setRelationType(relationType);
        switch (relationType) {
            case "parent":
                vo.setRelationTypeDesc("上级");
                break;
            case "child":
                vo.setRelationTypeDesc("下级");
                break;
            default:
                vo.setRelationTypeDesc("未知");
        }

        // 查询归属代理用户名
        if (member.getAgentUserId() != null) {
            User agent = userService.getById(member.getAgentUserId());
            if (agent != null) {
                vo.setAgentUsername(agent.getUsername());
            }
        }

        return vo;
    }

    /**
     * 为关系列表填充代理用户名
     */
}
