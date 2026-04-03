package com.centerser.backend.converter;

import com.centerser.backend.entity.member_recharge.MemberRecharge;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargeDetailVo;
import com.centerser.backend.entity.member_recharge.vo.MemberRechargePageVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 充值记录转换器
 */
@Mapper
public interface MemberRechargeConverter {

    MemberRechargeConverter INSTANCE = Mappers.getMapper(MemberRechargeConverter.class);

    MemberRechargePageVo toPageVo(MemberRecharge entity);

    List<MemberRechargePageVo> toPageVoList(List<MemberRecharge> records);

    MemberRechargeDetailVo toDetailVo(MemberRecharge entity);
}
