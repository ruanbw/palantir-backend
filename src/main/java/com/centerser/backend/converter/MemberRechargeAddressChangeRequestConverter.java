package com.centerser.backend.converter;

import com.centerser.backend.entity.member_recharge_address_change_request.MemberRechargeAddressChangeRequest;
import com.centerser.backend.entity.member_recharge_address_change_request.vo.MemberRechargeAddressChangeRequestPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 充值地址变更申请转换
 */
@Mapper
public interface MemberRechargeAddressChangeRequestConverter {

    MemberRechargeAddressChangeRequestConverter INSTANCE =
            Mappers.getMapper(MemberRechargeAddressChangeRequestConverter.class);

    @Mapping(target = "agentUsername", ignore = true)
    @Mapping(target = "memberUsername", ignore = true)
    @Mapping(target = "contact", ignore = true)
    MemberRechargeAddressChangeRequestPageVo toPageVo(MemberRechargeAddressChangeRequest entity);

    List<MemberRechargeAddressChangeRequestPageVo> toPageVoList(List<MemberRechargeAddressChangeRequest> records);
}
