package com.centerser.backend.service;

import com.centerser.backend.entity.public_config.PublicConfig;
import com.centerser.backend.mapper.PublicConfigMapper;
import org.springframework.stereotype.Service;

/**
 * 公共配置（MySQL）读写
 *
 * @author rbw
 * @since 2026-03-27
 */
@Service
public class PublicConfigService {

    private static final Long CONFIG_ID = 1L;

    private final PublicConfigMapper publicConfigMapper;

    public PublicConfigService(PublicConfigMapper publicConfigMapper) {
        this.publicConfigMapper = publicConfigMapper;
    }

    /**
     * 从 MySQL 读取公共配置；不存在时返回空对象。
     */
    public PublicConfig get() {
        PublicConfig config = publicConfigMapper.selectById(CONFIG_ID);
        if (config == null) {
            return new PublicConfig();
        }
        return config;
    }

    /**
     * 将公共配置写入 MySQL（更新 id=1 的记录）。
     */
    public void save(PublicConfig config) {
        PublicConfig safe = (config == null) ? new PublicConfig() : config;
        safe.setId(CONFIG_ID);
        publicConfigMapper.updateById(safe);
    }
}
