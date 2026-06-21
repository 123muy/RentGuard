package com.rentguard.service;

import com.rentguard.common.cache.CacheConstants;
import com.rentguard.common.cache.CacheService;
import com.rentguard.vo.DashboardVo;
import org.springframework.stereotype.Service;

/**
 * 首页仪表盘缓存服务
 */
@Service
public class HomeCacheService {

    private final CacheService cacheService;
    private final StatisticsService statisticsService;

    public HomeCacheService(CacheService cacheService, StatisticsService statisticsService) {
        this.cacheService = cacheService;
        this.statisticsService = statisticsService;
    }

    public DashboardVo getDashboard() {
        return cacheService.getWithProtection(
                CacheConstants.DASHBOARD_KEY,
                DashboardVo.class,
                CacheConstants.DASHBOARD_TTL,
                () -> statisticsService.getDashboard()
        );
    }

    public String getHotDistricts() {
        return cacheService.getWithProtection(
                CacheConstants.HOT_DISTRICTS_KEY,
                String.class,
                CacheConstants.HOT_DISTRICTS_TTL,
                () -> "[]"
        );
    }
}