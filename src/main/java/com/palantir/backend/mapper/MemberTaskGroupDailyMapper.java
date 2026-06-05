package com.palantir.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.palantir.backend.entity.member.MemberTaskGroupDaily;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface MemberTaskGroupDailyMapper extends BaseMapper<MemberTaskGroupDaily> {

    @Insert("""
        INSERT INTO t_member_task_group_daily (
            member_id,
            stat_date,
            completed_groups,
            create_at,
            update_at
        )
        VALUES (
            #{memberId},
            #{statDate},
            1,
            NOW(),
            NOW()
        )
        ON DUPLICATE KEY UPDATE
            completed_groups = completed_groups + 1,
            update_at = NOW()
        """)
    int incrCompletedGroups(
            @Param("memberId") Long memberId,
            @Param("statDate") LocalDate statDate
    );

    @Select("""
        SELECT completed_groups
        FROM t_member_task_group_daily
        WHERE member_id = #{memberId}
          AND stat_date = #{statDate}
        """)
    Integer selectCompletedGroups(
            @Param("memberId") Long memberId,
            @Param("statDate") LocalDate statDate
    );
}
