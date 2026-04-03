package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.withdrawal.MemberWithdrawal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员提现记录 Mapper
 */
@Mapper
public interface MemberWithdrawalMapper extends BaseMapper<MemberWithdrawal> {

    @Select("""
            select count(distinct w.member_id)
            from t_member_withdrawal w
            inner join t_member m on m.id = w.member_id and m.account_kind = 'formal'
            where w.withdraw_at >= #{start}
              and w.withdraw_at < #{end}
            """)
    long countDistinctFormalMembersTodayWithdrew(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("""
            select sum(w.amount)
            from t_member_withdrawal w
            inner join t_member m on m.id = w.member_id and m.account_kind = 'formal'
            where w.withdraw_at >= #{start}
              and w.withdraw_at < #{end}
            """)
    BigDecimal sumFormalTodayWithdrawalAmount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}

