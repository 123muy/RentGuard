package com.rentguard.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentguard.annotation.OperationLog;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.result.Result;
import com.rentguard.dto.HouseAddDto;
import com.rentguard.dto.HouseExportVo;
import com.rentguard.dto.HouseQueryDto;
import com.rentguard.dto.HouseUpdateDto;
import com.rentguard.service.HouseInfoService;
import com.rentguard.service.NotificationService;
import com.rentguard.vo.HouseDetailVo;
import com.rentguard.vo.HouseVo;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 房源控制器
 * 处理房源CRUD、分页查询、条件筛选、Excel导出等请求
 */
@RestController
@RequestMapping("/house")
public class HouseController {

    private static final Logger log = LoggerFactory.getLogger(HouseController.class);

    private final HouseInfoService houseInfoService;
    private final NotificationService notificationService;

    public HouseController(HouseInfoService houseInfoService, NotificationService notificationService) {
        this.houseInfoService = houseInfoService;
        this.notificationService = notificationService;
    }

    /**
     * 分页查询房源列表，支持多条件筛选
     * GET /api/house
     */
    @OperationLog("查询房源列表")
    @GetMapping
    public Result<IPage<HouseVo>> list(HouseQueryDto queryDto) {
        IPage<HouseVo> page = houseInfoService.listWithCondition(queryDto);
        return Result.success(page);
    }

    /**
     * 查看房源详情
     * GET /api/house/{id}
     */
    @OperationLog("查看房源详情")
    @GetMapping("/{id}")
    public Result<HouseDetailVo> detail(@PathVariable Long id) {
        HouseDetailVo detailVo = houseInfoService.getDetail(id);
        return Result.success(detailVo);
    }

    /**
     * 新增房源
     * POST /api/house
     */
    @OperationLog("新增房源")
    @PostMapping
    public Result<HouseDetailVo> add(@Valid @RequestBody HouseAddDto addDto) {
        Long userId = getCurrentUserId();
        HouseDetailVo detailVo = houseInfoService.addHouse(addDto, userId);
        notificationService.notifyHouseAddSuccess(userId, detailVo.getId(), detailVo.getTitle());
        return Result.success("房源添加成功", detailVo);
    }

    /**
     * 编辑房源
     * PUT /api/house
     */
    @OperationLog("编辑房源")
    @PutMapping
    public Result<HouseDetailVo> update(@Valid @RequestBody HouseUpdateDto updateDto) {
        Long userId = getCurrentUserId();
        HouseDetailVo detailVo = houseInfoService.updateHouse(updateDto, userId);
        return Result.success("房源更新成功", detailVo);
    }

    /**
     * 删除房源（逻辑删除）
     * DELETE /api/house/{id}
     */
    @OperationLog("删除房源")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        houseInfoService.deleteHouse(id, userId);
        return Result.success("房源已删除");
    }

    // ==================== Excel导出 ====================

    /**
     * 导出房源列表为Excel（.xlsx格式）
     *
     * 请求方式：GET
     * 请求路径：/api/house/export
     *
     * 支持条件筛选导出，参数与分页查询一致：
     * ?keyword=关键词&district=区域&minRent=1000&maxRent=5000&houseType=两室一厅&status=1
     *
     * 响应为文件下载，浏览器会触发Excel文件保存
     *
     * @param queryDto 查询筛选条件，支持按关键词、区域、租金、户型、状态筛选
     * @param response HTTP响应对象
     */
    @OperationLog("导出房源Excel")
    @GetMapping("/export")
    public void export(HouseQueryDto queryDto, HttpServletResponse response) {
        try {
            log.info("房源Excel导出开始，关键词：{}", queryDto.getKeyword());

            // 查询所有符合条件的数据（不分页）
            List<HouseExportVo> exportList = houseInfoService.exportHouses(queryDto);

            if (exportList.isEmpty()) {
                throw new BusinessException(400, "没有符合条件的数据可以导出");
            }

            // 生成文件名：房源导出_20260614_153000.xlsx
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "房源导出_" + timestamp + ".xlsx";

            // 设置HTTP响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition",
                    "attachment; filename*=UTF-8''" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));

            // 使用EasyExcel写入数据
            EasyExcel.write(response.getOutputStream(), HouseExportVo.class)
                    .sheet("房源列表")          // Sheet名称
                    .doWrite(exportList);       // 写入数据

            log.info("房源Excel导出成功，数量：{}，文件名：{}", exportList.size(), fileName);

        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("房源Excel导出失败：{}", e.getMessage(), e);
            throw new BusinessException(500, "Excel导出失败：" + e.getMessage());
        }
    }

    /**
     * 从SecurityContext获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}