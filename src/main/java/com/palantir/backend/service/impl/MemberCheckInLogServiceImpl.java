package com.palantir.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.palantir.backend.entity.member_check_in_log.MemberCheckInLog;
import com.palantir.backend.mapper.MemberCheckInLogMapper;
import com.palantir.backend.service.MemberCheckInLogService;
import org.springframework.stereotype.Service;

@Service
public class MemberCheckInLogServiceImpl extends ServiceImpl<MemberCheckInLogMapper, MemberCheckInLog>
        implements MemberCheckInLogService {
}

