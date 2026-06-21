package com.rentguard.controller;

import com.rentguard.common.result.Result;
import com.rentguard.service.StatisticsService;
import com.rentguard.vo.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据统计控制器
 * 提供各类数据聚合统计接口，供前端ECharts图表展示
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /** 获取所有统计数据汇总 */
    @GetMapping
    public Result<Map<String, Object>> all() {
        Map<String, Object> stats = statisticsService.getAllStats();
        return Result.success(stats);
    }

    /** 首页Dashboard统计 */
    @GetMapping("/dashboard")
    public Result<DashboardVo> dashboard() {
        return Result.success(statisticsService.getDashboard());
    }

    /** 近7天新增房源趋势 */
    @GetMapping("/trend")
    public Result<List<TrendVo>> trend() {
        return Result.success(statisticsService.getHouseTrend7Days());
    }

    /** 各区域月租金统计 */
    @GetMapping("/district-rent")
    public Result<List<DistrictRentVo>> districtRent() {
        return Result.success(statisticsService.getDistrictRentStats());
    }

    /** 户型占比统计 */
    @GetMapping("/house-type-ratio")
    public Result<List<HouseTypeRatioVo>> houseTypeRatio() {
        return Result.success(statisticsService.getHouseTypeRatio());
    }

    /** OCR使用次数统计 */
    @GetMapping("/ocr-usage")
    public Result<List<TrendVo>> ocrUsage() {
        return Result.success(statisticsService.getOcrUsageStats());
    }
}