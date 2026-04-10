package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.public_config.PublicConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 公共配置 Mapper
 */
@Mapper
public interface PublicConfigMapper extends BaseMapper<PublicConfig> {

    /**
     * 获取唯一的配置记录（id=1）
     */
    @Select("SELECT * FROM t_public_config WHERE id = 1")
    PublicConfig selectOneConfig();
}
