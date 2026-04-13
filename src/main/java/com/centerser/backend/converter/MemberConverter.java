package com.centerser.backend.converter;

import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.MemberRegisterDto;
import com.centerser.backend.entity.member.dto.SaveMemberDto;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.entity.member.vo.MemberPageVo;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import java.util.List;

/**
 * 会员转换器
 */
@Mapper
public interface MemberConverter {
    MemberConverter INSTANCE = Mappers.getMapper(MemberConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "taskCommission", ignore = true)
    @Mapping(target = "downlineCommission", ignore = true)
    @Mapping(target = "depositAmount", ignore = true)
    @Mapping(target = "numberDeposits", ignore = true)
    @Mapping(target = "withdrawalAmount", ignore = true)
    @Mapping(target = "numberWithdrawals", ignore = true)
    @Mapping(target = "availableBalance", ignore = true)
    @Mapping(target = "frozenAmount", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "checkInAt", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "rechargeNetwork", ignore = true)
    @Mapping(target = "rechargeAddress", ignore = true)
    @Mapping(target = "withdrawNetwork", ignore = true)
    @Mapping(target = "withdrawAddress", ignore = true)
    @Mapping(target = "withdrawCurrency", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "withdrawForbidden", ignore = true)
    @Mapping(target = "taskForbidden", ignore = true)
    @Mapping(target = "reputation", ignore = true)
    @Mapping(target = "completedTasks", ignore = true)
    @Mapping(target = "chain1", ignore = true)
    @Mapping(target = "chain1Amount", ignore = true)
    @Mapping(target = "chain2", ignore = true)
    @Mapping(target = "chain2Amount", ignore = true)
    @Mapping(target = "chain3", ignore = true)
    @Mapping(target = "chain3Amount", ignore = true)
    @Mapping(target = "comboCount", ignore = true)
    @Mapping(target = "chainVersion", ignore = true)
    @Mapping(target = "parentMemberId", ignore = true)
    @Mapping(target = "agentUserId", ignore = true)
    Member toMember(SaveMemberDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vipLevel", ignore = true)
    @Mapping(target = "availableBalance", ignore = true)
    @Mapping(target = "frozenAmount", ignore = true)
    @Mapping(target = "taskCommission", ignore = true)
    @Mapping(target = "downlineCommission", ignore = true)
    @Mapping(target = "depositAmount", ignore = true)
    @Mapping(target = "numberDeposits", ignore = true)
    @Mapping(target = "withdrawalAmount", ignore = true)
    @Mapping(target = "numberWithdrawals", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "checkInAt", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "accountKind", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "rechargeNetwork", ignore = true)
    @Mapping(target = "rechargeAddress", ignore = true)
    @Mapping(target = "withdrawNetwork", ignore = true)
    @Mapping(target = "withdrawAddress", ignore = true)
    @Mapping(target = "withdrawCurrency", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "withdrawForbidden", ignore = true)
    @Mapping(target = "taskForbidden", ignore = true)
    @Mapping(target = "agentUserId", ignore = true)
    @Mapping(target = "reputation", ignore = true)
    @Mapping(target = "completedTasks", ignore = true)
    @Mapping(target = "completedTaskGroups", ignore = true)
    @Mapping(target = "chain1", ignore = true)
    @Mapping(target = "chain1Amount", ignore = true)
    @Mapping(target = "chain2", ignore = true)
    @Mapping(target = "chain2Amount", ignore = true)
    @Mapping(target = "chain3", ignore = true)
    @Mapping(target = "chain3Amount", ignore = true)
    @Mapping(target = "comboCount", ignore = true)
    @Mapping(target = "chainVersion", ignore = true)
    @Mapping(target = "parentMemberId", ignore = true)
    Member toMember(MemberRegisterDto dto);

    @Mapping(target = "username", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "taskCommission", ignore = true)
    @Mapping(target = "downlineCommission", ignore = true)
    @Mapping(target = "depositAmount", ignore = true)
    @Mapping(target = "numberDeposits", ignore = true)
    @Mapping(target = "withdrawalAmount", ignore = true)
    @Mapping(target = "numberWithdrawals", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "checkInAt", ignore = true)
    @Mapping(target = "ip", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "availableBalance", ignore = true)
    @Mapping(target = "frozenAmount", ignore = true)
    @Mapping(target = "rechargeNetwork", ignore = true)
    @Mapping(target = "rechargeAddress", ignore = true)
    @Mapping(target = "withdrawNetwork", ignore = true)
    @Mapping(target = "withdrawAddress", ignore = true)
    @Mapping(target = "withdrawCurrency", ignore = true)
    @Mapping(target = "withdrawForbidden", ignore = true)
    @Mapping(target = "taskForbidden", ignore = true)
    @Mapping(target = "completedTasks", ignore = true)
    @Mapping(target = "chain1", ignore = true)
    @Mapping(target = "chain1Amount", ignore = true)
    @Mapping(target = "chain2", ignore = true)
    @Mapping(target = "chain2Amount", ignore = true)
    @Mapping(target = "chain3", ignore = true)
    @Mapping(target = "chain3Amount", ignore = true)
    @Mapping(target = "comboCount", ignore = true)
    @Mapping(target = "chainVersion", ignore = true)
    Member toMember(UpdateMemberDto dto);

    @Mapping(target = "totalTasks", ignore = true)
    @Mapping(target = "taskProgressPercent", ignore = true)
    @Mapping(target = "loginLog", ignore = true)
    @Mapping(target = "vipLevelDetail", ignore = true)
    @Mapping(target = "agentUsername", ignore = true)
    @Mapping(target = "parentMemberUsername", ignore = true)
    @Mapping(target = "totalAvailableBalance", ignore = true)
    MemberPageVo toPageVo(Member member);

    List<MemberPageVo> toPageVoList(List<Member> records);

    @Mapping(target = "totalTasks", ignore = true)
    @Mapping(target = "taskProgressPercent", ignore = true)
    @Mapping(target = "vipLevelDetail", ignore = true)
    @Mapping(target = "agentUsername", ignore = true)
    @Mapping(target = "parentMemberUsername", ignore = true)
    @Mapping(target = "totalAvailableBalance", ignore = true)
    @Mapping(target = "pendingWithdrawConfigRequestCount", ignore = true)
    @Mapping(target = "pendingWithdrawConfigRequestNetwork", ignore = true)
    @Mapping(target = "pendingWithdrawConfigRequestCurrency", ignore = true)
    @Mapping(target = "pendingWithdrawConfigRequestAddress", ignore = true)
    @Mapping(target = "pendingWithdrawConfigRequestCreateAt", ignore = true)
    MemberDetailVo toDetailVo(Member member);

    @AfterMapping
    default void calculateTotalAvailableBalance(@MappingTarget MemberPageVo vo) {
        BigDecimal availableBalance = vo.getAvailableBalance() != null ? vo.getAvailableBalance() : BigDecimal.ZERO;
        BigDecimal taskCommission = vo.getTaskCommission() != null ? vo.getTaskCommission() : BigDecimal.ZERO;
        BigDecimal downlineCommission = vo.getDownlineCommission() != null ? vo.getDownlineCommission() : BigDecimal.ZERO;
        vo.setTotalAvailableBalance(availableBalance.add(taskCommission).add(downlineCommission));
    }

    @AfterMapping
    default void calculateTotalAvailableBalance(@MappingTarget MemberDetailVo vo) {
        BigDecimal availableBalance = vo.getAvailableBalance() != null ? vo.getAvailableBalance() : BigDecimal.ZERO;
        BigDecimal taskCommission = vo.getTaskCommission() != null ? vo.getTaskCommission() : BigDecimal.ZERO;
        BigDecimal downlineCommission = vo.getDownlineCommission() != null ? vo.getDownlineCommission() : BigDecimal.ZERO;
        vo.setTotalAvailableBalance(availableBalance.add(taskCommission).add(downlineCommission));
    }
}
