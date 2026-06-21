package com.rentguard.controller;

import com.rentguard.common.result.Result;
import com.rentguard.service.HomeCacheService;
import com.rentguard.service.StatisticsService;
import com.rentguard.vo.DashboardVo;
import com.rentguard.vo.DistrictRentVo;
import com.rentguard.vo.HouseVo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页仪表盘控制器
 * 提供仪表盘统计、最新房源、热门区域数据
 */
@RestController
public class HomeController {

    private final HomeCacheService homeCacheService;
    private final StatisticsService statisticsService;

    public HomeController(HomeCacheService homeCacheService, StatisticsService statisticsService) {
        this.homeCacheService = homeCacheService;
        this.statisticsService = statisticsService;
    }

    /**
     * GET /api/home
     * Returns dashboard stats, latest houses, and hot districts
     */
    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        DashboardVo dashboard = homeCacheService.getDashboard();

        // Get latest houses and hot districts
        List<HouseVo> latestHouses = statisticsService.getLatestHouses(10);
        List<DistrictRentVo> hotDistricts = statisticsService.getDistrictRentStats();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalHouses", dashboard.getHouseCount() != null ? dashboard.getHouseCount() : 0);
        stats.put("totalUsers", dashboard.getUserCount() != null ? dashboard.getUserCount() : 0);
        stats.put("monthNewHouses", dashboard.getTodayHouseCount() != null ? dashboard.getTodayHouseCount() : 0);
        stats.put("totalOcrRecords", dashboard.getOcrCount() != null ? dashboard.getOcrCount() : 0);

        Map<String, Object> result = new HashMap<>();
        result.put("stats", stats);
        result.put("latestHouses", latestHouses);
        result.put("hotDistricts", hotDistricts);

        return Result.success(result);
    }
}