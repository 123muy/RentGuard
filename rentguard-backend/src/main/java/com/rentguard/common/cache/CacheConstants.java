package com.rentguard.common.cache;

import java.util.concurrent.TimeUnit;

/**
 * Redis缓存全局常量类
 * 统一管理所有缓存Key前缀、缓存过期时间、缓存防护策略常量
 * 所有Redis读写操作全部复用本类静态常量，避免硬编码字符串
 */
public class CacheConstants {

    // ====================== Redis缓存Key前缀定义 ======================
    /** 用户登录Token缓存前缀，拼接用户ID：user:login:1 */
    public static final String USER_LOGIN_KEY = "user:login:";
    /** 用户基础信息缓存前缀，拼接用户ID：user:info:1 */
    public static final String USER_INFO_KEY = "user:info:";
    /** 首页仪表盘统计数据缓存key */
    public static final String DASHBOARD_KEY = "dashboard:stats";
    /** 热门区域房源统计缓存key */
    public static final String HOT_DISTRICTS_KEY = "hot:districts";
    /** 房源分页列表缓存前缀，拼接筛选条件hash：house:list:xxx */
    public static final String HOUSE_LIST_PREFIX = "house:list:";

    // ====================== 各类缓存过期时间（单位：秒） ======================
    /** 登录凭证缓存过期时长：7200秒 = 2小时 */
    public static final long LOGIN_CACHE_TTL = 7200L;
    /** 用户信息缓存过期时长：3600秒 = 1小时 */
    public static final long USER_INFO_TTL = 3600L;
    /** 仪表盘统计缓存过期时长：600秒 = 10分钟 */
    public static final long DASHBOARD_TTL = 600L;
    /** 热门区域缓存过期时长：3600秒 = 1小时 */
    public static final long HOT_DISTRICTS_TTL = 3600L;
    /** 房源列表分页缓存过期时长：300秒 = 5分钟 */
    public static final long HOUSE_LIST_TTL = 300L;

    // ====================== 缓存防穿透通用配置 ======================
    /** 空数据占位缓存过期时间：60秒，查询数据库无数据时缓存空值，防止频繁击穿DB */
    public static final long NULL_VALUE_TTL = 60L;
    /** 空数据占位符字符串，数据库无记录时存入Redis的标记值，区分真实业务数据 */
    public static final String NULL_VALUE_PLACEHOLDER = "::NULL_VALUE::";

    // ====================== 缓存防雪崩通用配置 ======================
    /** 缓存过期随机偏移比例：0.2=20%，在原有过期时间基础上随机增减，避免大量key同时过期 */
    public static final double AVALANCHE_RANDOM_RATIO = 0.2;

    // ====================== 默认时间单位 ======================
    /** 全局缓存过期时间统一单位：秒 */
    public static final TimeUnit DEFAULT_TIME_UNIT = TimeUnit.SECONDS;
}