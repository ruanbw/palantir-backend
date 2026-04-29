package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.optimization.OptimizationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优化记录Mapper
 */
@Mapper
public interface OptimizationRecordMapper extends BaseMapper<OptimizationRecord> {

    /**
     * 统计会员指定时间范围内的优化次数
     */
    @Select("SELECT COUNT(*) FROM t_optimization_record WHERE member_id = #{memberId} AND create_at >= #{startTime} AND create_at < #{endTime}")
    Long countByMemberIdAndTimeRange(@Param("memberId") Long memberId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计会员指定时间范围内的累计利润
     */
    @Select("SELECT COALESCE(SUM(profit), 0) FROM t_optimization_record WHERE member_id = #{memberId} AND status = 'completed' AND create_at >= #{startTime} AND create_at < #{endTime}")
    BigDecimal sumProfitByMemberIdAndTimeRange(@Param("memberId") Long memberId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计会员累计优化次数
     */
    @Select("SELECT COUNT(*) FROM t_optimization_record WHERE member_id = #{memberId}")
    Long countTotalByMemberId(@Param("memberId") Long memberId);

    /**
     * 统计会员累计利润
     */
    @Select("SELECT COALESCE(SUM(profit), 0) FROM t_optimization_record WHERE member_id = #{memberId} AND status = 'completed'")
    BigDecimal sumTotalProfitByMemberId(@Param("memberId") Long memberId);

    /**
     * 获取会员最新的未提交优化记录
     */
    @Select("SELECT * FROM t_optimization_record WHERE member_id = #{memberId} AND status = 'submitted' ORDER BY create_at DESC LIMIT 1")
    OptimizationRecord getLatestSubmittedByMemberId(@Param("memberId") Long memberId);
}
