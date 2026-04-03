package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.member_recharge.MemberRecharge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员充值记录 Mapper
 */
@Mapper
public interface MemberRechargeMapper extends BaseMapper<MemberRecharge> {

    @Select("""
            select count(distinct r.member_id)
            from t_member_recharge r
            inner join t_member m on m.id = r.member_id and m.account_kind = 'formal'
            where r.recharge_at >= #{start}
              and r.recharge_at < #{end}
            """)
    long countDistinctFormalMembersTodayRecharged(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("""
            select sum(r.amount)
            from t_member_recharge r
            inner join t_member m on m.id = r.member_id and m.account_kind = 'formal'
            where r.recharge_at >= #{start}
              and r.recharge_at < #{end}
            """)
    BigDecimal sumFormalTodayRechargeAmount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
