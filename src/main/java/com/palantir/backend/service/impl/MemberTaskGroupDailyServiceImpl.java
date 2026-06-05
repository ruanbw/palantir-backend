package com.palantir.backend.service.impl;

import com.palantir.backend.mapper.MemberTaskGroupDailyMapper;
import com.palantir.backend.service.MemberTaskGroupDailyService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class MemberTaskGroupDailyServiceImpl implements MemberTaskGroupDailyService {

    private final MemberTaskGroupDailyMapper memberTaskGroupDailyMapper;

    public MemberTaskGroupDailyServiceImpl(MemberTaskGroupDailyMapper memberTaskGroupDailyMapper) {
        this.memberTaskGroupDailyMapper = memberTaskGroupDailyMapper;
    }

    @Override
    public void incrCompletedGroups(Long memberId, LocalDate statDate) {
        if (memberId == null || statDate == null) {
            return;
        }
        memberTaskGroupDailyMapper.incrCompletedGroups(memberId, statDate);
    }

    @Override
    public int getCompletedGroups(Long memberId, LocalDate statDate) {
        if (memberId == null || statDate == null) {
            return 0;
        }
        Integer value = memberTaskGroupDailyMapper.selectCompletedGroups(memberId, statDate);
        return value == null ? 0 : value;
    }
}
