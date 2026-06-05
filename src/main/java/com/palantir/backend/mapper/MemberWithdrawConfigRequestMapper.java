package com.palantir.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.palantir.backend.entity.member_withdraw_config_request.MemberWithdrawConfigRequest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberWithdrawConfigRequestMapper extends BaseMapper<MemberWithdrawConfigRequest> {
}
