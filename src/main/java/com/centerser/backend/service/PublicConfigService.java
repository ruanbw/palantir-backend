package com.centerser.backend.service;

import com.centerser.backend.entity.public_config.PublicConfig;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 公共配置（Redis）读写
 *
 * @author rbw
 * @since 2026-03-27
 */
@Service
public class PublicConfigService {

    private static final String REDIS_KEY_PUBLIC_CONFIG = "app:public-config";

    private final RedisTemplate<String, PublicConfig> publicConfigRedisTemplate;

    public PublicConfigService(RedisTemplate<String, PublicConfig> publicConfigRedisTemplate) {
        this.publicConfigRedisTemplate = publicConfigRedisTemplate;
    }

    /**
     * 从 Redis 读取公共配置；不存在时返回空对象。
     */
    public PublicConfig get() {
        PublicConfig cached = publicConfigRedisTemplate.opsForValue().get(REDIS_KEY_PUBLIC_CONFIG);
        if (cached == null) {
            return new PublicConfig();
        }
        return cached;
    }

    /**
     * 将公共配置写入 Redis（覆盖原值，不设过期时间）。
     */
    public void save(PublicConfig config) {
        PublicConfig safe = (config == null) ? new PublicConfig() : config;
        publicConfigRedisTemplate.opsForValue().set(REDIS_KEY_PUBLIC_CONFIG, safe);
    }
}
