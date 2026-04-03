package com.centerser.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.login_log.LoginLogEntity;

import java.util.List;

/**
 * 登录日志Mapper接口
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLogEntity> {

    /**
     * 查询指定会员ID的“最新一条登录日志”（每个会员只取一条）。
     *
     * 规则：按 `t_login_log.id` 取最大值（与插入顺序一致，等价于最新 create_at 的那条）。
     */
    @Select({
            "<script>",
            "SELECT l.*",
            "FROM t_login_log l",
            "JOIN (",
            "  SELECT member_id, MAX(id) AS max_id",
            "  FROM t_login_log",
            "  WHERE member_id IN",
            "  <foreach collection='memberIds' item='id' open='(' separator=',' close=')'>",
            "    #{id}",
            "  </foreach>",
            "  GROUP BY member_id",
            ") x ON l.id = x.max_id",
            "</script>"
    })
    List<LoginLogEntity> selectLatestByMemberIds(@Param("memberIds") List<Long> memberIds);
}

