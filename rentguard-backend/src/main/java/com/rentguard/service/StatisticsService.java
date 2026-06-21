package com.rentguard.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rentguard.common.cache.CacheConstants;
import com.rentguard.common.cache.CacheService;
import com.rentguard.entity.HouseInfo;
import com.rentguard.entity.OcrRecord;
import com.rentguard.mapper.HouseInfoMapper;
import com.rentguard.mapper.OcrRecordMapper;
import com.rentguard.mapper.SysUserMapper;
import com.rentguard.vo.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计服务
 */
@Service
public class StatisticsService {

    private final HouseInfoMapper houseInfoMapper;
    private final OcrRecordMapper ocrRecordMapper;
    private final SysUserMapper sysUserMapper;
    private final CacheService cacheService;

    public StatisticsService(HouseInfoMapper houseInfoMapper, OcrRecordMapper ocrRecordMapper,
                             SysUserMapper sysUserMapper, CacheService cacheService) {
        this.houseInfoMapper = houseInfoMapper;
        this.ocrRecordMapper = ocrRecordMapper;
        this.sysUserMapper = sysUserMapper;
        this.cacheService = cacheService;
    }

    public Map<String, Object> getAllStats() {
        Map<String, Object> map = new HashMap<>();
        map.put("dashboard", getDashboard());
        map.put("trend", getHouseTrend7Days());
        map.put("districtRent", getDistrictRentStats());
        map.put("houseTypeRatio", getHouseTypeRatio());
        map.put("ocrUsage", getOcrUsageStats());
        return map;
    }

    public DashboardVo getDashboard() {
        Long houseCount = houseInfoMapper.selectCount(null);
        Long ocrCount = ocrRecordMapper.selectCount(null);
        Long userCount = sysUserMapper.selectCount(null);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Long monthNewHouseCount = houseInfoMapper.selectCount(
                new LambdaQueryWrapper<HouseInfo>().ge(HouseInfo::getCreateTime, monthStart));

        DashboardVo vo = new DashboardVo();
        vo.setHouseCount(houseCount);
        vo.setNoteCount(0L);
        vo.setFileCount(0L);
        vo.setOcrCount(ocrCount);
        vo.setUserCount(userCount);
        vo.setTodayHouseCount(monthNewHouseCount);
        return vo;
    }

    public List<TrendVo> getHouseTrend7Days() {
        List<TrendVo> list = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            Long count = houseInfoMapper.selectCount(
                    new LambdaQueryWrapper<HouseInfo>()
                            .ge(HouseInfo::getCreateTime, start)
                            .lt(HouseInfo::getCreateTime, end));
            TrendVo vo = new TrendVo();
            vo.setDate(date.toString());
            vo.setCount(count);
            list.add(vo);
        }
        return list;
    }

    public List<DistrictRentVo> getDistrictRentStats() {
        List<HouseInfo> all = houseInfoMapper.selectList(null);
        Map<String, List<BigDecimal>> districtMap = all.stream()
                .filter(h -> h.getDistrict() != null)
                .collect(Collectors.groupingBy(HouseInfo::getDistrict,
                        Collectors.mapping(HouseInfo::getRent, Collectors.toList())));

        return districtMap.entrySet().stream().map(entry -> {
            DistrictRentVo vo = new DistrictRentVo();
            vo.setDistrict(entry.getKey());
            List<BigDecimal> rents = entry.getValue().stream().filter(Objects::nonNull).collect(Collectors.toList());
            double avg = rents.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0);
            double min = rents.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
            double max = rents.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
            vo.setAvgRent(BigDecimal.valueOf(avg));
            vo.setMinRent(BigDecimal.valueOf(min));
            vo.setMaxRent(BigDecimal.valueOf(max));
            vo.setCount((long) rents.size());
            return vo;
        }).collect(Collectors.toList());
    }

    public List<HouseTypeRatioVo> getHouseTypeRatio() {
        List<HouseInfo> all = houseInfoMapper.selectList(null);
        Map<String, Long> typeCount = all.stream()
                .filter(h -> h.getHouseType() != null)
                .collect(Collectors.groupingBy(HouseInfo::getHouseType, Collectors.counting()));

        long total = typeCount.values().stream().mapToLong(Long::longValue).sum();

        return typeCount.entrySet().stream().map(entry -> {
            HouseTypeRatioVo vo = new HouseTypeRatioVo();
            vo.setHouseType(entry.getKey());
            vo.setCount(entry.getValue());
            vo.setPercentage(total > 0 ? (double) entry.getValue() / total * 100 : 0);
            return vo;
        }).collect(Collectors.toList());
    }

    public List<TrendVo> getOcrUsageStats() {
        List<TrendVo> list = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            Long count = ocrRecordMapper.selectCount(
                    new LambdaQueryWrapper<OcrRecord>()
                            .ge(OcrRecord::getCreateTime, start)
                            .lt(OcrRecord::getCreateTime, end));
            TrendVo vo = new TrendVo();
            vo.setDate(date.toString());
            vo.setCount(count);
            list.add(vo);
        }
        return list;
    }
    /**
     * Get latest houses limited by count
     */
    public List<HouseVo> getLatestHouses(int limit) {
        List<HouseInfo> list = houseInfoMapper.selectList(
                new LambdaQueryWrapper<HouseInfo>()
                        .orderByDesc(HouseInfo::getCreateTime)
                        .last("LIMIT " + limit));
        return list.stream().map(HouseVo::fromEntity).collect(Collectors.toList());
    }
}
