package com.rentguard.controller;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentguard.annotation.OperationLog;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.result.Result;
import com.rentguard.common.utils.UploadProgressTracker;
import com.rentguard.entity.HouseFile;
import com.rentguard.service.FileService;
import com.rentguard.service.NotificationService;
import com.rentguard.vo.FileVo;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件管理控制器
 * 处理文件上传、下载、预览、删除、签名URL
 */
@RestController
@RequestMapping("/file")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    private final FileService fileService;
    private final UploadProgressTracker progressTracker;
    private final NotificationService notificationService;

    public FileController(FileService fileService, UploadProgressTracker progressTracker,
                          NotificationService notificationService) {
        this.fileService = fileService;
        this.progressTracker = progressTracker;
        this.notificationService = notificationService;
    }

    @OperationLog("query files")
    @GetMapping
    public Result<IPage<FileVo>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) Long houseId,
                                      @RequestParam(required = false) Long noteId) {
        Page<HouseFile> page = new Page<>(pageNum, pageSize);
        Long userId = getCurrentUserId();
        IPage<FileVo> filePage = fileService.listFiles(page, houseId, noteId, userId);
        return Result.success(filePage);
    }

    @OperationLog("upload file")
    @PostMapping("/upload")
    public Result<FileVo> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(required = false) Long houseId,
                                 @RequestParam(required = false) Long noteId) {
        Long userId = getCurrentUserId();
        String uploadId = IdUtil.fastSimpleUUID();
        progressTracker.createProgress(uploadId);

        try {
            progressTracker.updateProgress(uploadId, 0, "Receiving file...");
            log.info("Upload request: name={}, size={}, userId={}", file.getOriginalFilename(), file.getSize(), userId);

            progressTracker.updateProgress(uploadId, 30, "Processing...");
            progressTracker.updateProgress(uploadId, 50, "Uploading to MinIO...");
            FileVo fileVo = fileService.uploadFile(file, houseId, noteId, userId);

            // 上传成功后立即生成签名预览URL，前端可直接使用
            String previewUrl = fileService.getPreviewUrl(fileVo.getId());
            fileVo.setPreviewUrl(previewUrl);

            progressTracker.markCompleted(uploadId, fileVo.getId());
            notificationService.notifyFileUploadComplete(userId, fileVo.getId(), fileVo.getOriginalName());

            return Result.success("Upload success", fileVo);

        } catch (BusinessException e) {
            progressTracker.markFailed(uploadId, e.getMessage());
            throw e;
        } catch (IOException e) {
            progressTracker.markFailed(uploadId, e.getMessage());
            throw new BusinessException(500, "Upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/progress/{uploadId}")
    public Result<UploadProgressTracker.ProgressInfo> getProgress(@PathVariable String uploadId) {
        UploadProgressTracker.ProgressInfo progress = progressTracker.getProgress(uploadId);
        if (progress == null) {
            return Result.error(404, "Upload task not found");
        }
        return Result.success(progress);
    }

    /**
     * 获取MinIO签名URL（免登录认证）
     * GET /api/file/signed-url/{id}
     * 签名URL自身有时效性，无需JWT鉴权，可直接用于浏览器访问
     */
    @GetMapping("/signed-url/{id}")
    public Result<String> getSignedUrl(@PathVariable Long id) {
        String signedUrl = fileService.getPreviewUrl(id);
        return Result.success("Signature URL generated", signedUrl);
    }

    @OperationLog("download file")
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        fileService.downloadFile(id, response);
    }

    @GetMapping("/preview/{id}")
    public void preview(@PathVariable Long id, HttpServletResponse response) throws IOException {
        fileService.previewFile(id, response);
    }

    @OperationLog("delete file")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) throws IOException {
        fileService.deleteFile(id);
        return Result.success("File deleted");
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "Not logged in");
        }
        return (Long) authentication.getPrincipal();
    }
}
