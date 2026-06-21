package com.rentguard.common.cache;

import java.util.concurrent.TimeUnit;

/**
 * Cache Constants
 */
public class CacheConstants {

    // Cache keys
    public static final String USER_LOGIN_KEY = "user:login:";
    public static final String USER_INFO_KEY = "user:info:";
    public static final String DASHBOARD_KEY = "dashboard:stats";
    public static final String HOT_DISTRICTS_KEY = "hot:districts";
    public static final String HOUSE_LIST_PREFIX = "house:list:";

    // TTL values (seconds)
    public static final long LOGIN_CACHE_TTL = 7200L;
    public static final long USER_INFO_TTL = 3600L;
    public static final long DASHBOARD_TTL = 600L;
    public static final long HOT_DISTRICTS_TTL = 3600L;
    public static final long HOUSE_LIST_TTL = 300L;

    // Null value TTL (shorter, prevents cache penetration)
    public static final long NULL_VALUE_TTL = 60L;
    public static final String NULL_VALUE_PLACEHOLDER = "::NULL_VALUE::";

    // Cache avalanche protection: random offset ratio
    public static final double AVALANCHE_RANDOM_RATIO = 0.2;

    // Default time unit
    public static final TimeUnit DEFAULT_TIME_UNIT = TimeUnit.SECONDS;
}