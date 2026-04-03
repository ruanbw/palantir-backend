package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.entity.member_check_in_log.MemberCheckInLog;
import com.centerser.backend.mapper.MemberCheckInLogMapper;
import com.centerser.backend.service.MemberCheckInLogService;
import org.springframework.stereotype.Service;

@Service
public class MemberCheckInLogServiceImpl extends ServiceImpl<MemberCheckInLogMapper, MemberCheckInLog>
        implements MemberCheckInLogService {
}

