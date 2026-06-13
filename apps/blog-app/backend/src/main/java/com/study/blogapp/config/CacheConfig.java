package com.study.blogapp.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

// ─────────────────────────────────────────────────────────────
// CacheConfig — Redis 기반 캐시 설정
//
//  @EnableCaching → @Cacheable/@CacheEvict 활성화
//  값 직렬화는 JSON. 단, record(DTO)는 final이라 기본 타이핑(@class)이 안 붙음
//  → 역직렬화 실패. 그래서 모든 타입에 타입정보를 넣는 EVERYTHING 타이핑 사용.
//  TTL 10분.
// ─────────────────────────────────────────────────────────────
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public RedisCacheConfiguration cacheConfiguration() {
        // 캐시 전용 ObjectMapper: 모든 타입에 @class 정보 기록 → record도 정확히 복원
        ObjectMapper mapper = new ObjectMapper();
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.EVERYTHING,
                JsonTypeInfo.As.PROPERTY);
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(mapper);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }
}
