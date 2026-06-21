package com.rentguard.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentguard.annotation.OperationLog;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.result.Result;
import com.rentguard.dto.OcrQueryDto;
import com.rentguard.dto.OcrSaveDto;
import com.rentguard.service.NotificationService;
import com.rentguard.service.OcrRecordService;
import com.rentguard.vo.OcrRecordVo;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * OCR识别控制器
 * 前端Tesseract.js完成识别后，保存识别结果到后端
 */
@RestController
@RequestMapping("/ocr")
public class OcrController {

    private static final Logger log = LoggerFactory.getLogger(OcrController.class);

    private final OcrRecordService ocrRecordService;
    private final NotificationService notificationService;

    public OcrController(OcrRecordService ocrRecordService, NotificationService notificationService) {
        this.ocrRecordService = ocrRecordService;
        this.notificationService = notificationService;
    }

    /**
     * 分页查询OCR识别历史
     * GET /api/ocr
     */
    @GetMapping
    public Result<IPage<OcrRecordVo>> list(OcrQueryDto queryDto) {
        IPage<OcrRecordVo> page = ocrRecordService.listRecords(queryDto);
        return Result.success(page);
    }

    /**
     * 查看单条OCR识别详情
     * GET /api/ocr/{id}
     */
    @GetMapping("/{id}")
    public Result<OcrRecordVo> detail(@PathVariable Long id) {
        OcrRecordVo recordVo = ocrRecordService.getDetail(id);
        return Result.success(recordVo);
    }

    /**
     * 保存OCR识别结果
     * POST /api/ocr
     */
    @OperationLog("保存OCR记录")
    @PostMapping
    public Result<OcrRecordVo> save(@Valid @RequestBody OcrSaveDto saveDto) {
        Long userId = getCurrentUserId();
        OcrRecordVo recordVo = ocrRecordService.saveRecord(saveDto, userId);

        // WebSocket推送OCR识别完成通知
        notificationService.notifyOcrComplete(userId, recordVo.getId(), recordVo.getExtractedAddress());

        log.info("用户{}保存OCR记录成功，记录ID：{}", userId, recordVo.getId());
        return Result.success("OCR记录保存成功", recordVo);
    }

    /**
     * 删除OCR记录
     * DELETE /api/ocr/{id}
     */
    @OperationLog("删除OCR记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        ocrRecordService.deleteRecord(id, userId);
        return Result.success("OCR记录已删除");
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}