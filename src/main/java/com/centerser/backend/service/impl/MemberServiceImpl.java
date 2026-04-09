package com.centerser.backend.service.impl;

import com.centerser.backend.mapper.LoginLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.MemberConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.MemberAccountKind;
import com.centerser.backend.entity.member.MemberStatus;
import com.centerser.backend.entity.member.dto.MemberChainDto;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.entity.member.vo.MemberPageVo;
import com.centerser.backend.entity.member.vo.MemberRelationVo;
import com.centerser.backend.entity.public_config.PublicConfig;
import com.centerser.backend.entity.viplevel.VipLevelEnum;
import com.centerser.backend.entity.viplevel.vo.VipLevelDetailVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.member_check_in_log.MemberCheckInLog;
import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import com.centerser.backend.mapper.MemberMapper;
import com.centerser.backend.service.MemberCheckInLogService;
import com.centerser.backend.service.MemberRechargeService;
import com.centerser.backend.service.MemberService;
import com.centerser.backend.service.MemberWithdrawalService;
import com.centerser.backend.service.NetworkAddressService;
import com.centerser.backend.service.PublicConfigService;
import com.centerser.backend.service.UserService;
import com.centerser.backend.entity.network_address.NetworkAddress;
import com.centerser.backend.config.satoken.StpMemberUtil;
import com.centerser.backend.constant.RedisCacheKeys;
import com.centerser.backend.utils.EncryptionUtil;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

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

    private static final String BACKEND_RECHARGE_TYPE = "后台充值";

    /** 后台赠送余额对应充值记录类型 */
    private static final String BACKEND_GIFT_RECHARGE_TYPE = "后台赠送";

    private static final String REGISTER_GIFT_RECHARGE_TYPE = "注册赠送";

    private static final String BACKEND_WITHDRAW_TYPE = "后台扣款";

    private static final String MEMBER_WITHDRAW_TYPE = "用户提现";

    private static final String LEDGER_CURRENCY = "USD";

    private static final String BACKEND_NETWORK_PLACEHOLDER = "后台";

    private static final String BACKEND_ADDRESS_PLACEHOLDER = "-";

    private static final String DEFAULT_TRADE_PASSWORD = "123456";

    @Override
    public Page<MemberPageVo> pageMember(Long current, Long size, String username, String mobile, Long vipLevel,
            String accountKind) {
        Page<Member> page = new Page<>(current, size);
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(username), "username", username);
        queryWrapper.like(StringUtils.isNotBlank(mobile), "mobile", mobile);
        queryWrapper.eq(vipLevel != null, "vip_level", vipLevel);
        queryWrapper.eq(StringUtils.isNotBlank(accountKind), "account_kind", accountKind);
        queryWrapper.orderByDesc("create_at");
        Page<Member> result = this.page(page, queryWrapper);
        List<MemberPageVo> records = MemberConverter.INSTANCE.toPageVoList(result.getRecords());

        // 连表查询：对本页会员，按登录日志创建时间取最新一条（每人1条）
        if (records != null && !records.isEmpty()) {
            List<Long> memberIds = records.stream().map(MemberPageVo::getId).collect(Collectors.toList());
            List<com.centerser.backend.entity.login_log.LoginLogEntity> latestLogs = loginLogMapper
                    .selectLatestByMemberIds(memberIds);
            Map<Long, com.centerser.backend.entity.login_log.LoginLogEntity> logMap = latestLogs.stream()
                    .collect(Collectors.toMap(com.centerser.backend.entity.login_log.LoginLogEntity::getMemberId,
                            Function.identity()));

            for (MemberPageVo vo : records) {
                com.centerser.backend.entity.login_log.LoginLogEntity log = logMap.get(vo.getId());
                vo.setLoginLog(log);
            }
        }

        fillAgentUsernamesForPage(records);
        fillVipLevelDetailsForPage(records);
        fillParentMemberInfoForPage(records);

        return new Page<>(records, result.getCurrent(), result.getSize(), result.getTotal());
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
        Member patch = new Member();
        patch.setId(memberId);
        patch.setLastLoginAt(LocalDateTime.now());
        if (StringUtils.isNotBlank(clientIp)) {
            patch.setIp(StringUtils.left(clientIp, 64));
        }
        this.updateById(patch);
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
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
        }

        LocalDate today = LocalDate.now();
        LocalDate targetDate = (checkInDate == null) ? today : checkInDate;
        if (targetDate.isAfter(today)) {
            return Optional.of("签到日期不能晚于今天");
        }

        // 以日志表作为“是否已签到”的权威来源（并发下由唯一索引兜底）
        boolean already = memberCheckInLogService.query()
                .eq("member_id", memberId)
                .eq("check_in_date", targetDate)
                .one() != null;
        if (already) {
            return Optional.of("该日期已签到");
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
                return Optional.of("签到失败");
            }
        } catch (DuplicateKeyException ignore) {
            // 唯一索引(member_id, check_in_date) 并发兜底
            return Optional.of("该日期已签到");
        }

        Member patch = new Member();
        patch.setId(memberId);
        patch.setCheckInAt(checkInAt);
        return this.updateById(patch) ? Optional.empty() : Optional.of("签到失败");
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
        recharge.setRechargeType(REGISTER_GIFT_RECHARGE_TYPE);
        recharge.setRechargeAt(now);
        recharge.setCreateAt(now);
        recharge.setUpdateAt(now);
        memberRechargeService.save(recharge);

        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.eq(Member::getId, member.getId());
        uw.setSql("available_balance = available_balance + " + amount.toPlainString());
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

        if (dto.getMobile() != null) {
            if (StringUtils.isBlank(dto.getMobile())) {
                existing.setMobile(null);
            } else {
                if (isMobileOccupiedByOther(dto.getId(), dto.getMobile())) {
                    return false;
                }
                existing.setMobile(dto.getMobile());
            }
        }

        if (dto.getVipLevel() != null) {
            existing.setVipLevel(dto.getVipLevel());
        }

        if (dto.getAccountKind() != null) {
            if (StringUtils.isBlank(dto.getAccountKind())) {
                existing.setAccountKind(MemberAccountKind.formal.getValue());
            } else {
                if (!MemberAccountKind.isValid(dto.getAccountKind())) {
                    return false;
                }
                existing.setAccountKind(dto.getAccountKind());
            }
        }

        // 处理归属代理账号（根据username查询并设置agentUserId）
        if (StringUtils.isNotBlank(dto.getAgentUsername())) {
            User agent = userService.getUserByUserName(StringUtils.trim(dto.getAgentUsername()));
            if (agent == null || !userService.isValidAgentUserId(agent.getId())) {
                return false;
            }
            existing.setAgentUserId(agent.getId());
        }

        if (StringUtils.isNotBlank(dto.getPassword())) {
            existing.setPassword(dto.getPassword());
            registerBefore(existing);
        }

        if (StringUtils.isNotBlank(dto.getTradePassword())) {
            existing.setTradePassword(dto.getTradePassword());
            registerBefore(existing);
        }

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
            return Optional.of("参数无效");
        }
        if (StringUtils.isBlank(newTradePassword)) {
            return Optional.of("新密码不能为空");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        // 未设置过交易密码：允许直接设置新密码（不校验旧密码）
        if (StringUtils.isNotBlank(member.getTradePassword())) {
            if (StringUtils.isBlank(oldTradePassword)) {
                return Optional.of("旧密码不能为空");
            }
            if (oldTradePassword.equals(newTradePassword)) {
                return Optional.of("新密码不能与旧密码相同");
            }
            boolean ok = EncryptionUtil.checkToSalt(oldTradePassword, member.getTradePassword());
            if (!ok) {
                return Optional.of("旧交易密码错误");
            }
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setTradePassword(EncryptionUtil.encryptToSalt(newTradePassword));
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> changeLoginPassword(Long memberId, String oldPassword, String newPassword) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        if (StringUtils.isBlank(oldPassword) || StringUtils.isBlank(newPassword)) {
            return Optional.of("旧密码与新密码不能为空");
        }
        if (oldPassword.equals(newPassword)) {
            return Optional.of("新密码不能与旧密码相同");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        if (StringUtils.isBlank(member.getPassword())) {
            return Optional.of("登录密码未设置");
        }
        boolean ok = EncryptionUtil.checkToSalt(oldPassword, member.getPassword());
        if (!ok) {
            return Optional.of("旧登录密码错误");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setPassword(EncryptionUtil.encryptToSalt(newPassword));
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> updateWithdrawConfig(Long memberId, String withdrawNetwork, String withdrawCurrency,
            String withdrawAddress) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        if (StringUtils.isBlank(withdrawNetwork) || StringUtils.isBlank(withdrawCurrency)
                || StringUtils.isBlank(withdrawAddress)) {
            return Optional.of("提现网络、提现币种和提现地址不能为空");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setWithdrawNetwork(withdrawNetwork.trim());
        patch.setWithdrawCurrency(withdrawCurrency.trim());
        patch.setWithdrawAddress(withdrawAddress.trim());
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateRechargeAddress(Long memberId, String rechargeNetwork,
            String rechargeAddress) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        if (StringUtils.isBlank(rechargeNetwork) || StringUtils.isBlank(rechargeAddress)) {
            return Optional.of("充值网络与充值地址不能为空");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setRechargeNetwork(rechargeNetwork.trim());
        patch.setRechargeAddress(rechargeAddress.trim());
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> memberWithdraw(Long memberId, BigDecimal amount, String tradePassword) {
        if (memberId == null || amount == null || StringUtils.isBlank(tradePassword)) {
            return Optional.of("参数无效");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("提现金额必须大于0");
        }

        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        if (Boolean.TRUE.equals(member.getWithdrawForbidden())) {
            return Optional.of("暂时无法提现，请联系客服");
        }
        if (!isWithdrawGrabShiftOn()) {
            return Optional.of("暂时无法提现，请联系客服");
        }
        if (StringUtils.isBlank(member.getTradePassword())) {
            return Optional.of("交易密码未设置");
        }
        if (!EncryptionUtil.checkToSalt(tradePassword, member.getTradePassword())) {
            return Optional.of("交易密码错误");
        }
        if (StringUtils.isBlank(member.getWithdrawNetwork()) || StringUtils.isBlank(member.getWithdrawCurrency())
                || StringUtils.isBlank(member.getWithdrawAddress())) {
            return Optional.of("请先设置提现网络、提现币种和提现地址");
        }

        // 1. 信誉分判断：信誉分不足60不能提现
        Integer reputation = member.getReputation();
        if (reputation == null || reputation < 60) {
            return Optional.of("信誉分不足，无法提现");
        }

        // 2. 任务完成判断：需要先完成一组任务才能提现
        // TODO: 后续补充具体判断逻辑（检查当前周期已完成任务数是否满足要求）
        // Integer completedTasks = member.getCompletedTasks();
        // if (completedTasks == null || completedTasks < 需要完成的任务数) {
        //     return Optional.of("请先完成一组任务后再提现");
        // }

        // 3. 最低提现金额判断（使用公共配置中的 minWithdrawAmount）
        PublicConfig config = publicConfigService.get();
        BigDecimal minWithdrawAmount = (config != null)
                ? BigDecimal.valueOf(config.getMinWithdrawAmount()) : BigDecimal.ZERO;
        if (amount.compareTo(minWithdrawAmount) < 0) {
            return Optional.of("提现金额不能低于最低提现金额：" + minWithdrawAmount + " USD");
        }

        BigDecimal availBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        BigDecimal taskCommission = member.getTaskCommission() == null ? BigDecimal.ZERO : member.getTaskCommission();
        BigDecimal totalAvail = availBalance.add(taskCommission);
        if (totalAvail.compareTo(amount) < 0) {
            return Optional.of("可用余额不足");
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
            return Optional.of("提现记录保存失败");
        }

        // 计算扣减金额：优先从taskCommission扣减，不足部分从availableBalance扣减
        BigDecimal commissionToDeduct = taskCommission.compareTo(amount) >= 0 ? amount : taskCommission;
        BigDecimal balanceToDeduct = amount.subtract(commissionToDeduct);

        LambdaUpdateWrapper<Member> withdrawUw = new LambdaUpdateWrapper<>();
        withdrawUw.eq(Member::getId, memberId);
        // 校验条件：availableBalance足够扣减balanceToDeduct
        withdrawUw.ge(Member::getAvailableBalance, balanceToDeduct);
        // 发起提现：先冻结金额（审核通过再计入提现统计）
        if (commissionToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            withdrawUw.setSql("task_commission = task_commission - " + commissionToDeduct.toPlainString());
        }
        if (balanceToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            withdrawUw.setSql("available_balance = available_balance - " + balanceToDeduct.toPlainString());
        }
        withdrawUw.setSql("frozen_amount = frozen_amount + " + amount.toPlainString());
        withdrawUw.set(Member::getUpdateAt, now);
        if (!this.update(withdrawUw)) {
            return Optional.of("可用余额不足或更新失败，请重试");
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
        if (member.getComboCount() == null) {
            member.setComboCount(0);
        }

        // requireInviter=true：前台注册；requireInviter=false：后台创建（默认允许直接登录）
        member.setStatus(requireInviter ? MemberStatus.pending.getValue() : MemberStatus.normal.getValue());

        if (StringUtils.isBlank(member.getAccountKind())) {
            member.setAccountKind(MemberAccountKind.formal.getValue());
        }
        if (member.getWithdrawForbidden() == null) {
            member.setWithdrawForbidden(Boolean.FALSE);
        }

        // 测试用户：从网络地址管理随机选择一条设置提现配置
        if (MemberAccountKind.test.getValue().equals(member.getAccountKind())) {
            setRandomWithdrawConfigForTestUser(member);
        }
    }

    /**
     * 为测试用户随机设置提现配置
     */
    private void setRandomWithdrawConfigForTestUser(Member member) {
        try {
            // 随机获取一条网络地址记录
            NetworkAddress networkAddress = networkAddressService.getBaseMapper()
                    .selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<NetworkAddress>()
                            .orderByAsc("RAND()")
                            .last("LIMIT 1"))
                    .stream().findFirst().orElse(null);

            if (networkAddress != null) {
                member.setWithdrawNetwork(networkAddress.getNetwork());
                member.setWithdrawAddress(networkAddress.getAddress());
                // 币种默认使用 USD，如果有网络地址中的特殊需求可调整
                member.setWithdrawCurrency(LEDGER_CURRENCY);
            }
        } catch (Exception e) {
            // 随机设置失败不影响注册流程
            log.warn("为测试用户随机设置提现配置失败: {}", e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> toggleLoginAllowed(Long memberId) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
        }
        String s = existing.getStatus();
        if (!MemberStatus.normal.getValue().equals(s) && !MemberStatus.pending.getValue().equals(s)) {
            return Optional.of("会员状态异常，无法切换");
        }
        String next = MemberStatus.normal.getValue().equals(s)
                ? MemberStatus.pending.getValue()
                : MemberStatus.normal.getValue();
        Member patch = new Member();
        patch.setId(memberId);
        patch.setStatus(next);
        patch.setUpdateAt(LocalDateTime.now());
        if (!this.updateById(patch)) {
            return Optional.of("更新失败");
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
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
        }
        boolean forbidden = Boolean.TRUE.equals(existing.getWithdrawForbidden());
        Member patch = new Member();
        patch.setId(memberId);
        patch.setWithdrawForbidden(!forbidden);
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    public void startWithdrawGrabShift() {
        stringRedisTemplate.opsForValue().set(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON, Boolean.TRUE.toString());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int endWithdrawGrabShift() {
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<Member> uw = new LambdaUpdateWrapper<>();
        uw.set(Member::getRechargeNetwork, null);
        uw.set(Member::getRechargeAddress, null);
        uw.set(Member::getUpdateAt, now);
        int n = baseMapper.update(null, uw);
        stringRedisTemplate.opsForValue().set(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON, Boolean.FALSE.toString());
        return n;
    }

    private boolean isWithdrawGrabShiftOn() {
        String v = stringRedisTemplate.opsForValue().get(RedisCacheKeys.MEMBER_WITHDRAW_GRAB_SHIFT_ON);
        return Boolean.parseBoolean(v);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminGiftBalance(Long memberId, BigDecimal amount) {
        if (memberId == null || amount == null) {
            return Optional.of("参数无效");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("赠送金额必须为正数");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }
        return applyBackendRechargeIncrease(member, amount, BACKEND_GIFT_RECHARGE_TYPE);
    }

    /**
     * 后台增加可用余额并写入充值记录（正数）
     */
    private Optional<String> applyBackendRechargeIncrease(Member member, BigDecimal delta, String rechargeType) {
        Long memberId = member.getId();
        LocalDateTime now = LocalDateTime.now();
        MemberRecharge recharge = new MemberRecharge();
        recharge.setMemberId(memberId);
        recharge.setMemberUsername(member.getUsername());
        recharge.setContact(member.getMobile());
        recharge.setAmount(delta);
        recharge.setCurrency(LEDGER_CURRENCY);
        recharge.setRechargeType(rechargeType);
        recharge.setRechargeAt(now);
        recharge.setCreateAt(now);
        recharge.setUpdateAt(now);
        if (!memberRechargeService.save(recharge)) {
            return Optional.of("充值记录保存失败");
        }

        LambdaUpdateWrapper<Member> rechargeUw = new LambdaUpdateWrapper<>();
        rechargeUw.eq(Member::getId, memberId);
        rechargeUw.setSql("available_balance = available_balance + " + delta.toPlainString());
        rechargeUw.setSql("deposit_amount = deposit_amount + " + delta.toPlainString());
        rechargeUw.setSql("number_deposits = number_deposits + 1");
        rechargeUw.set(Member::getUpdateAt, now);
        if (!this.update(rechargeUw)) {
            return Optional.of("更新会员余额失败");
        }
        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminAdjustBalance(Long memberId, BigDecimal signedAmount) {
        if (memberId == null || signedAmount == null) {
            return Optional.of("参数无效");
        }
        if (signedAmount.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.of("变动金额不能为 0");
        }
        Member member = this.getById(memberId);
        if (member == null) {
            return Optional.of("会员不存在");
        }

        if (signedAmount.compareTo(BigDecimal.ZERO) > 0) {
            return applyBackendRechargeIncrease(member, signedAmount, BACKEND_RECHARGE_TYPE);
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal deduct = signedAmount.abs();
        BigDecimal availBalance = member.getAvailableBalance() == null ? BigDecimal.ZERO : member.getAvailableBalance();
        BigDecimal taskCommission = member.getTaskCommission() == null ? BigDecimal.ZERO : member.getTaskCommission();
        BigDecimal totalAvail = availBalance.add(taskCommission);
        if (totalAvail.compareTo(deduct) < 0) {
            return Optional.of("可用余额不足");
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
            return Optional.of("提现记录保存失败");
        }

        LambdaUpdateWrapper<Member> withdrawUw = new LambdaUpdateWrapper<>();
        withdrawUw.eq(Member::getId, memberId);
        withdrawUw.ge(Member::getAvailableBalance, deduct);
        withdrawUw.setSql("available_balance = available_balance - " + deduct.toPlainString());
        withdrawUw.setSql("withdrawal_amount = withdrawal_amount + " + deduct.toPlainString());
        withdrawUw.setSql("number_withdrawals = number_withdrawals + 1");
        withdrawUw.set(Member::getUpdateAt, now);
        if (!this.update(withdrawUw)) {
            return Optional.of("可用余额不足或更新失败，请重试");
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateChain(Long memberId, MemberChainDto dto) {
        if (memberId == null || dto == null) {
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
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
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminUpdateComboCount(Long memberId, Integer comboCount) {
        if (memberId == null || comboCount == null || comboCount < 0) {
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
        }
        Member patch = new Member();
        patch.setId(memberId);
        patch.setComboCount(comboCount);
        patch.setUpdateAt(LocalDateTime.now());
        return this.updateById(patch) ? Optional.empty() : Optional.of("更新失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Optional<String> adminCancelChain(Long memberId) {
        if (memberId == null) {
            return Optional.of("参数无效");
        }
        Member existing = this.getById(memberId);
        if (existing == null) {
            return Optional.of("会员不存在");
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
        uw.set(Member::getUpdateAt, LocalDateTime.now());
        return this.update(uw) ? Optional.empty() : Optional.of("取消失败");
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
                // 上级的下级数量需要重新计算（不包含当前查询节点）
                long parentChildrenCount = this.query().eq("parent_member_id", parent.getId()).count();
                parentVo.setDirectChildrenCount((int) parentChildrenCount);
                result.add(parentVo);
            }
        }

        // 3. 添加自己
        MemberRelationVo selfVo = convertToRelationVo(currentMember, "self");
        selfVo.setDirectChildrenCount(children.size());
        result.add(selfVo);

        // 4. 添加直接下级
        for (Member child : children) {
            MemberRelationVo childVo = convertToRelationVo(child, "child");
            result.add(childVo);
        }

        // 填充代理用户名
        fillAgentUsernamesForRelations(result);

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
        vo.setId(member.getId());
        vo.setUsername(member.getUsername());
        vo.setMobile(member.getMobile());
        vo.setStatus(member.getStatus());
        vo.setAccountKind(member.getAccountKind());
        vo.setVipLevel(member.getVipLevel());
        vo.setAvailableBalance(member.getAvailableBalance());
        vo.setTaskCommission(member.getTaskCommission());
        vo.setDownlineCommission(member.getDownlineCommission());

        // 计算总可用余额
        BigDecimal availableBalance = member.getAvailableBalance() != null ? member.getAvailableBalance() : BigDecimal.ZERO;
        BigDecimal taskCommission = member.getTaskCommission() != null ? member.getTaskCommission() : BigDecimal.ZERO;
        vo.setTotalAvailableBalance(availableBalance.add(taskCommission));

        vo.setDepositAmount(member.getDepositAmount());
        vo.setWithdrawalAmount(member.getWithdrawalAmount());
        vo.setLastLoginAt(member.getLastLoginAt());
        vo.setCreateAt(member.getCreateAt());
        vo.setAgentUserId(member.getAgentUserId());
        vo.setParentMemberId(member.getParentMemberId());

        // 设置关系类型
        vo.setRelationType(relationType);
        switch (relationType) {
            case "parent":
                vo.setRelationTypeDesc("上级");
                break;
            case "self":
                vo.setRelationTypeDesc("自己");
                break;
            case "child":
                vo.setRelationTypeDesc("下级");
                break;
            default:
                vo.setRelationTypeDesc("未知");
        }

        // 查询上级会员账号
        if (member.getParentMemberId() != null) {
            Member parent = this.getById(member.getParentMemberId());
            if (parent != null) {
                vo.setParentMemberUsername(parent.getUsername());
            }
        }

        // 查询直接下级数量
        long childrenCount = this.query().eq("parent_member_id", member.getId()).count();
        vo.setDirectChildrenCount((int) childrenCount);

        return vo;
    }

    /**
     * 为关系列表填充代理用户名
     */
    private void fillAgentUsernamesForRelations(List<MemberRelationVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> ids = new HashSet<>();
        for (MemberRelationVo vo : records) {
            if (vo.getAgentUserId() != null) {
                ids.add(vo.getAgentUserId());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, User> userMap = userService.listByIds(ids).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        for (MemberRelationVo vo : records) {
            if (vo.getAgentUserId() == null) {
                continue;
            }
            User u = userMap.get(vo.getAgentUserId());
            if (u != null) {
                vo.setAgentUsername(u.getUsername());
            }
        }
    }
}
