package com.rentguard.common.cache;

import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Cache Service with three-layer protection: penetration, avalanche, null-value
 */
@Component
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    private final RedisTemplate<String, Object> redisTemplate;

    public CacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== Cache read with protection ====================

    /**
     * Get cache with full protection.
     * 1. Null-value cache: stores placeholder for non-existent data to prevent cache penetration.
     * 2. Random TTL offset (+-20%): prevents cache avalanche.
     * 3. Fallback to DB: loads from database when cache miss.
     */
    public <T> T getWithProtection(String key, Class<T> type, long baseTtl, Supplier<T> dbLoader) {
        // Step 1: Try Redis
        Object cached = redisTemplate.opsForValue().get(key);

        if (cached != null) {
            // Check null-value placeholder
            if (CacheConstants.NULL_VALUE_PLACEHOLDER.equals(cached)) {
                log.debug("Cache hit null placeholder: key={}", key);
                return null;
            }

            // Convert and return
            T result = convertValue(cached, type);
            if (result != null) {
                log.debug("Cache hit: key={}", key);
                return result;
            }
        }

        // Step 2: Cache miss, load from database
        log.debug("Cache miss, loading from DB: key={}", key);
        T dbResult = dbLoader.get();

        // Step 3: Write back to cache with random TTL
        if (dbResult != null) {
            long actualTtl = addRandomOffset(baseTtl);
            redisTemplate.opsForValue().set(key, dbResult, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
            log.debug("Cache write (hit): key={}, ttl={}s", key, actualTtl);
        } else {
            // Store null-value placeholder to prevent cache penetration
            long nullTtl = CacheConstants.NULL_VALUE_TTL;
            redisTemplate.opsForValue().set(key, CacheConstants.NULL_VALUE_PLACEHOLDER,
                    nullTtl, CacheConstants.DEFAULT_TIME_UNIT);
            log.debug("Cache write (null): key={}, ttl={}s", key, nullTtl);
        }

        return dbResult;
    }

    // ==================== List cache with protection ====================

    /**
     * Get list cache with protection against empty results.
     */
    public <T> java.util.List<T> getListWithProtection(String key, Class<T> elementType,
                                                        long baseTtl, Supplier<java.util.List<T>> dbLoader) {
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof java.util.List) {
            log.debug("List cache hit: key={}", key);
            @SuppressWarnings("unchecked")
            java.util.List<T> list = (java.util.List<T>) cached;
            return list;
        }
        if (CacheConstants.NULL_VALUE_PLACEHOLDER.equals(cached)) {
            log.debug("List cache hit null placeholder: key={}", key);
            return java.util.Collections.emptyList();
        }

        java.util.List<T> dbResult = dbLoader.get();
        if (dbResult != null && !dbResult.isEmpty()) {
            long actualTtl = addRandomOffset(baseTtl);
            redisTemplate.opsForValue().set(key, dbResult, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
        } else {
            redisTemplate.opsForValue().set(key, java.util.Collections.emptyList(),
                    CacheConstants.NULL_VALUE_TTL, CacheConstants.DEFAULT_TIME_UNIT);
        }
        return dbResult != null ? dbResult : java.util.Collections.emptyList();
    }

    // ==================== Cache write ====================

    /**
     * Set cache with random TTL offset for avalanche protection.
     */
    public void setWithRandomTtl(String key, Object value, long baseTtl) {
        long actualTtl = addRandomOffset(baseTtl);
        redisTemplate.opsForValue().set(key, value, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
    }

    /**
     * Set cache with specified TTL.
     */
    public void set(String key, Object value, long ttl, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, ttl, unit);
    }

    // ==================== Cache delete ====================

    /**
     * Delete one or more cache keys.
     */
    public void delete(String... keys) {
        for (String key : keys) {
            redisTemplate.delete(key);
        }
        log.debug("Cache deleted: keys={}", java.util.Arrays.toString(keys));
    }

    /**
     * Delete cache by pattern.
     */
    public void deleteByPattern(String pattern) {
        java.util.Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("Cache pattern delete: pattern={}, count={}", pattern, keys.size());
        }
    }

    // ==================== Cache utils ====================

    /**
     * Check if key exists.
     */
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * Get remaining TTL in seconds.
     */
    public Long getTtl(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    // ==================== Internal helpers ====================

    @SuppressWarnings("unchecked")
    private <T> T convertValue(Object cached, Class<T> type) {
        if (type.isInstance(cached)) {
            return (T) cached;
        }
        if (cached instanceof java.util.Map) {
            try {
                String json = JSONUtil.toJsonStr(cached);
                return JSONUtil.toBean(json, type);
            } catch (Exception e) {
                log.warn("Cache value conversion failed: targetType={}", type.getName());
                return null;
            }
        }
        return null;
    }

    /**
     * Add random offset (+-20%) to TTL for avalanche protection.
     */
    private long addRandomOffset(long baseTtl) {
        if (baseTtl <= 0) return baseTtl;
        double ratio = CacheConstants.AVALANCHE_RANDOM_RATIO;
        long offset = (long) (baseTtl * ratio);
        long randomOffset = ThreadLocalRandom.current().nextLong(-offset, offset + 1);
        long actualTtl = baseTtl + randomOffset;
        return Math.max(actualTtl, 1);
    }
}