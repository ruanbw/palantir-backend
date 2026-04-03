package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.member.Member;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 会员Mapper
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {

    @Select("""
            select count(1)
            from t_member
            where account_kind = 'formal'
              and create_at >= #{start}
              and create_at < #{end}
            """)
    long countTodayNewFormalMembers(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
