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
 * Redis缓存工具服务类
 * 统一封装Redis读写、删除、过期操作，内置工业级缓存三层防护
 * 三层防护机制：
 * 1. 防缓存穿透：数据库无数据时存入空占位符，避免频繁查询MySQL
 * 2. 防缓存雪崩：过期时间随机±20%偏移，打散批量缓存失效时间
 * 3. 空结果缓存：列表/单对象查不到数据都缓存，拦截恶意空查询
 */
@Component
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    // Spring Redis操作模板
    private final RedisTemplate<String, Object> redisTemplate;

    // 构造注入RedisTemplate
    public CacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== 【单对象缓存读取 带完整防护】 ====================
    /**
     * 查询缓存（自动处理穿透、雪崩）
     * 执行流程：
     * 1. 先查Redis，命中空占位符 → 直接返回null，不访问数据库
     * 2. 命中正常数据 → 类型转换后直接返回
     * 3. 缓存没数据 → 执行dbLoader函数查询数据库
     * 4. 数据库有数据：写入Redis，过期时间随机±20%防雪崩
     * 5. 数据库无数据：写入空占位符，短TTL防穿透
     *
     * @param key Redis缓存key前缀（CacheConstants常量）
     * @param type 返回数据实体类型
     * @param baseTtl 基础过期时间（秒）
     * @param dbLoader 数据库查询逻辑（函数，没缓存才执行）
     * @return 业务实体，无数据返回null
     */
    public <T> T getWithProtection(String key, Class<T> type, long baseTtl, Supplier<T> dbLoader) {
        // 1. 查询Redis缓存
        Object cached = redisTemplate.opsForValue().get(key);

        if (cached != null) {
            // 判断是空占位符：数据库不存在这条数据
            if (CacheConstants.NULL_VALUE_PLACEHOLDER.equals(cached)) {
                log.debug("缓存命中空占位符，数据不存在 key={}", key);
                return null;
            }
            // 转换缓存数据并返回
            T result = convertValue(cached, type);
            if (result != null) {
                log.debug("缓存命中 key={}", key);
                return result;
            }
        }

        // 2. 缓存未命中，执行数据库查询
        log.debug("缓存未命中，查询数据库 key={}", key);
        T dbResult = dbLoader.get();

        // 3. 回写Redis缓存
        if (dbResult != null) {
            // 计算随机偏移过期时间，防止雪崩
            long actualTtl = addRandomOffset(baseTtl);
            redisTemplate.opsForValue().set(key, dbResult, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
            log.debug("写入正常缓存 key={}, 实际过期{}秒", key, actualTtl);
        } else {
            // 数据库无数据，存入空占位符，短TTL
            long nullTtl = CacheConstants.NULL_VALUE_TTL;
            redisTemplate.opsForValue().set(key, CacheConstants.NULL_VALUE_PLACEHOLDER,
                    nullTtl, CacheConstants.DEFAULT_TIME_UNIT);
            log.debug("写入空值缓存 key={}, 过期{}秒", key, nullTtl);
        }

        return dbResult;
    }

    // ==================== 【列表集合缓存读取 带防护】 ====================
    /**
     * 查询列表缓存（分页房源、统计列表专用）
     * 区别于单对象：查不到数据返回空集合，业务不用频繁判null
     * @param key 缓存key
     * @param elementType 列表内实体类型
     * @param baseTtl 基础过期秒数
     * @param dbLoader 数据库分页查询逻辑
     * @return 列表，无数据返回空集合，不会返回null
     */
    public <T> java.util.List<T> getListWithProtection(String key, Class<T> elementType,
                                                       long baseTtl, Supplier<java.util.List<T>> dbLoader) {
        Object cached = redisTemplate.opsForValue().get(key);
        // 直接命中列表缓存
        if (cached instanceof java.util.List) {
            log.debug("列表缓存命中 key={}", key);
            @SuppressWarnings("unchecked")
            java.util.List<T> list = (java.util.List<T>) cached;
            return list;
        }
        // 命中空占位符，返回空列表
        if (CacheConstants.NULL_VALUE_PLACEHOLDER.equals(cached)) {
            log.debug("列表缓存命中空占位符 key={}", key);
            return java.util.Collections.emptyList();
        }

        // 缓存缺失，查库
        java.util.List<T> dbResult = dbLoader.get();
        // 有数据写入列表缓存
        if (dbResult != null && !dbResult.isEmpty()) {
            long actualTtl = addRandomOffset(baseTtl);
            redisTemplate.opsForValue().set(key, dbResult, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
        } else {
            // 无数据存入空列表缓存
            redisTemplate.opsForValue().set(key, java.util.Collections.emptyList(),
                    CacheConstants.NULL_VALUE_TTL, CacheConstants.DEFAULT_TIME_UNIT);
        }
        return dbResult != null ? dbResult : java.util.Collections.emptyList();
    }

    // ==================== 【手动写入缓存】 ====================
    /**
     * 写入缓存，自动增加随机过期偏移（更新数据时手动调用）
     * @param key 缓存key
     * @param value 要存入的数据
     * @param baseTtl 基础过期秒数
     */
    public void setWithRandomTtl(String key, Object value, long baseTtl) {
        long actualTtl = addRandomOffset(baseTtl);
        redisTemplate.opsForValue().set(key, value, actualTtl, CacheConstants.DEFAULT_TIME_UNIT);
    }

    /**
     * 原生写入缓存，自定义过期时间单位（不自动加随机偏移）
     * @param key 缓存key
     * @param value 缓存数据
     * @param ttl 过期时长
     * @param unit 时间单位 秒/分/时
     */
    public void set(String key, Object value, long ttl, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, ttl, unit);
    }

    // ==================== 【删除缓存】 ====================
    /**
     * 删除单个/多个缓存key（可变参数）
     * 新增/修改/删除业务数据后，清除旧缓存保证数据一致
     * @param keys 一个或多个缓存key
     */
    public void delete(String... keys) {
        for (String key : keys) {
            redisTemplate.delete(key);
        }
        log.debug("删除缓存 keys={}", java.util.Arrays.toString(keys));
    }

    /**
     * 模糊匹配批量删除缓存（如 house:list:* 全部清空房源列表缓存）
     * 注意：生产慎用keys命令，数据量大阻塞Redis
     * @param pattern 匹配前缀
     */
    public void deleteByPattern(String pattern) {
        java.util.Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("模糊删除缓存 匹配规则={}, 删除数量={}", pattern, keys.size());
        }
    }

    // ==================== 通用工具方法 ====================
    /**
     * 判断缓存key是否存在
     * @param key 缓存key
     * @return true存在 / false不存在
     */
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 获取缓存剩余过期时间（秒）
     * @param key 缓存key
     * @return -2=key不存在；-1=永久无过期；正数=剩余秒数
     */
    public Long getTtl(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    // ==================== 内部私有工具方法 ====================
    /**
     * 缓存对象类型转换工具
     * 1. 类型匹配直接强转；2. Map用Hutool JSON转实体；3. 转换失败返回null
     * @param cached Redis取出的原始对象
     * @param type 目标实体Class
     * @return 转换后的业务实体
     */
    @SuppressWarnings("unchecked")
    private <T> T convertValue(Object cached, Class<T> type) {
        // 类型完全匹配，直接返回
        if (type.isInstance(cached)) {
            return (T) cached;
        }
        // Redis Hash存储为Map，JSON转为实体类
        if (cached instanceof java.util.Map) {
            try {
                String json = JSONUtil.toJsonStr(cached);
                return JSONUtil.toBean(json, type);
            } catch (Exception e) {
                log.warn("缓存数据类型转换失败 目标类={}", type.getName());
                return null;
            }
        }
        return null;
    }

    /**
     * 给基础过期时间增加±20%随机偏移，解决缓存雪崩
     * 示例：基础600秒 → 实际480~720秒随机，避免大批量同时过期
     * @param baseTtl 基础过期秒数
     * @return 最终随机后的过期时间，最小1秒
     */
    private long addRandomOffset(long baseTtl) {
        if (baseTtl <= 0) return baseTtl;
        // 从常量读取20%偏移比例
        double ratio = CacheConstants.AVALANCHE_RANDOM_RATIO;
        long offset = (long) (baseTtl * ratio);
        // 生成 [-offset , offset] 随机数
        long randomOffset = ThreadLocalRandom.current().nextLong(-offset, offset + 1);
        long actualTtl = baseTtl + randomOffset;
        // 保底1秒，防止算出0/负数过期时间
        return Math.max(actualTtl, 1);
    }
}