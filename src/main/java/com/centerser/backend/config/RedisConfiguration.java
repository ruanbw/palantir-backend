package com.centerser.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.centerser.backend.entity.public_config.PublicConfig;

/**
 * Redis 配置
 */
@Configuration
public class RedisConfiguration {

    /**
     * 仅用于 Redis 序列化的 ObjectMapper，不作为全局 Bean，不影响 HTTP 等其它模块。
     */
    private static ObjectMapper createRedisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * 公共配置 RedisTemplate（Jackson 显式类型，避免反序列化为 LinkedHashMap）。
     */
    @Bean
    public RedisTemplate<String, PublicConfig> publicConfigRedisTemplate(RedisConnectionFactory connectionFactory) {
        Jackson2JsonRedisSerializer<PublicConfig> serializer =
                new Jackson2JsonRedisSerializer<>(createRedisObjectMapper(), PublicConfig.class);

        RedisTemplate<String, PublicConfig> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);
        template.afterPropertiesSet();
        return template;
    }
}
