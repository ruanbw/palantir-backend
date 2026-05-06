package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.MemberChainDto;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.entity.member.vo.MemberPageVo;
import com.centerser.backend.entity.member.vo.MemberRelationVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MemberService extends IService<Member> {

    Page<MemberPageVo> pageMember(Long current, Long size, String username, String mobile, Long vipLevel,
            String accountKind, String ip);

    /**
     * 根据 ID 获取会员，并进行代理归属校验。
     * 如果当前用户是代理类型且会员不属于该代理，返回 null。
     */
    Member getAccessibleById(Long id);

    Member getByUsername(String username);

    void recordLogin(Long memberId, String clientIp);

    /**
     * 会员签到：将最近签到时间更新为当前时间
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> checkIn(Long memberId);

    /**
     * 会员签到（可选指定日期）：
     * - checkInDate 为 null：将最近签到时间更新为当前时间
     * - checkInDate 非 null：将最近签到时间更新为该日期（当天 00:00:00）
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> checkIn(Long memberId, LocalDate checkInDate);

    boolean isUsernameOccupiedByOther(Long excludeId, String username);

    boolean isMobileOccupiedByOther(Long excludeId, String mobile);

    Member createMember(Member member, boolean requireInviter);

    Boolean updateMember(UpdateMemberDto dto);

    /**
     * 当前会员修改交易密码（校验旧密码后更新）
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> changeTradePassword(Long memberId, String oldTradePassword, String newTradePassword);

    /**
     * 当前会员修改登录密码（校验旧密码后更新）
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> changeLoginPassword(Long memberId, String oldPassword, String newPassword);

    /**
     * 会员端直接更新提现配置（无需后台审批）
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> memberUpdateWithdrawConfig(Long memberId, String withdrawNetwork, String withdrawCurrency, String withdrawAddress);

    /**
     * 后台为会员设置充值网络与充值地址
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> adminUpdateRechargeAddress(Long memberId, String rechargeNetwork, String rechargeAddress);

    /**
     * 会员发起提现：校验交易密码，写入提现记录并扣减可用余额。
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> memberWithdraw(Long memberId, BigDecimal amount, String tradePassword);

    /**
     * 后台加扣款：正数写入充值表并增加余额；负数写入提现表并扣减余额。
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> adminAdjustBalance(Long memberId, BigDecimal signedAmount);

    /**
     * 后台赠送余额：仅允许正数，写入充值表（类型为后台赠送）并增加可用余额。
     *
     * @return empty 表示成功，否则为错误原因文案
     */
    Optional<String> adminGiftBalance(Long memberId, BigDecimal amount);

    /**
     * 填充归属代理在系统用户侧的登录名（详情 VO）
     */
    void fillAgentUsername(MemberDetailVo vo);

    /**
     * 填充上级会员信息（详情 VO）
     */
    void fillParentMemberInfo(MemberDetailVo vo);

    /**
     * 填充总利润（历史优化利润累加）
     */
    void fillTotalProfit(MemberDetailVo vo);

    /**
     * 填充 VIP 等级详情（详情 VO）
     */
    void fillVipLevelDetail(MemberDetailVo vo);

    /**
     * 在 pending（不可登录）与 normal（可登录）之间切换；切至 pending 时踢下线前台会话
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> toggleLoginAllowed(Long memberId);

    /**
     * 切换「禁止提现」标记（仅拦截会员主动提现）
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> toggleWithdrawForbidden(Long memberId);

    /**
     * 切换「禁止任务」标记（禁止会员创建优化）
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> toggleTaskForbidden(Long memberId);

    /**
     * 提款抢单上班：Redis 标记为允许全局会员主动提现（单会员「禁止提现」仍优先）。
     */
    void startWithdrawGrabShift();

    /**
     * 提款抢单下班：全局禁止会员主动提现，并清空所有会员的充值网络与充值地址。
     *
     * @return 受影响的会员行数
     */
    int endWithdrawGrabShift();

    /**
     * 查询提款抢单是否处于上班状态
     */
    boolean isWithdrawGrabShiftOn();

    /**
     * 后台设置/更新会员连单（槽位、金额、版本）。
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> adminUpdateChain(Long memberId, MemberChainDto dto);

    /**
     * 后台修改会员组合次数。
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> adminUpdateComboCount(Long memberId, Integer comboCount);

    /**
     * 后台取消会员连单：清空槽位、金额、版本、组合次数。
     *
     * @return empty 表示成功，否则为错误原因
     */
    Optional<String> adminCancelChain(Long memberId);

    /**
     * 填充任务进度相关字段（totalTasks、taskProgressPercent）到详情 VO。
     * 需要先调用 fillVipLevelDetail 确保 vipLevelDetail 已填充。
     */
    void fillTaskProgress(MemberDetailVo vo);

    /**
     * 查询会员的上下级关系列表
     *
     * @param memberId 会员ID
     * @return 上下级关系列表（包含上级、自己、下级）
     */
    List<MemberRelationVo> getMemberRelations(Long memberId);
}
