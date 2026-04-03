package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.member_check_in_log.MemberCheckInLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员签到日志 Mapper
 */
@Mapper
public interface MemberCheckInLogMapper extends BaseMapper<MemberCheckInLog> {
}

