package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.viplevel.VipLevel;
import org.apache.ibatis.annotations.Mapper;

/**
 * VIP等级Mapper接口
 */
@Mapper
public interface VipLevelMapper extends BaseMapper<VipLevel> {
}

