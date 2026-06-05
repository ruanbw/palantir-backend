package com.palantir.backend.converter;

import com.palantir.backend.entity.withdrawal.MemberWithdrawal;
import com.palantir.backend.entity.withdrawal.vo.MemberWithdrawalDetailVo;
import com.palantir.backend.entity.withdrawal.vo.MemberWithdrawalPageVo;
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

