package com.centerser.backend.converter;

import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.MemberRegisterDto;
import com.centerser.backend.entity.member.dto.SaveMemberDto;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;
import com.centerser.backend.entity.member.vo.MemberDetailVo;
import com.centerser.backend.entity.member.vo.MemberPageVo;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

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
    Member toMember(UpdateMemberDto dto);

    MemberPageVo toPageVo(Member member);

    List<MemberPageVo> toPageVoList(List<Member> records);

    MemberDetailVo toDetailVo(Member member);
}
