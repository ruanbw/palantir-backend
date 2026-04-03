package com.centerser.backend.converter;

import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalDetailVo;
import com.centerser.backend.entity.withdrawal.vo.MemberWithdrawalPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 提现记录转换器
 */
@Mapper
public interface MemberWithdrawalConverter {

    MemberWithdrawalConverter INSTANCE = Mappers.getMapper(MemberWithdrawalConverter.class);

    MemberWithdrawalPageVo toPageVo(MemberWithdrawal entity);

    List<MemberWithdrawalPageVo> toPageVoList(List<MemberWithdrawal> records);

    MemberWithdrawalDetailVo toDetailVo(MemberWithdrawal entity);
}

