package com.rentguard.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.config.MinioConfig;
import com.rentguard.entity.HouseFile;
import com.rentguard.mapper.HouseFileMapper;
import com.rentguard.service.FileService;
import com.rentguard.vo.FileVo;
import io.minio.*;
import io.minio.http.Method;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件服务实现类
 * 处理文件上传、下载、预览、删除，包含所有权校验
 */
@Service
public class FileServiceImpl extends ServiceImpl<HouseFileMapper, HouseFile> implements FileService {

    private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "pdf", "doc", "docx");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final HouseFileMapper houseFileMapper;
    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public FileServiceImpl(HouseFileMapper houseFileMapper, MinioClient minioClient, MinioConfig minioConfig) {
        this.houseFileMapper = houseFileMapper;
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }

    @Override
    public IPage<FileVo> listFiles(Page<HouseFile> page, Long houseId, Long noteId, Long userId) {
        LambdaQueryWrapper<HouseFile> wrapper = new LambdaQueryWrapper<>();
        if (houseId != null) wrapper.eq(HouseFile::getHouseId, houseId);
        if (noteId != null) wrapper.eq(HouseFile::getNoteId, noteId);
        wrapper.orderByDesc(HouseFile::getCreateTime);
        IPage<HouseFile> filePage = houseFileMapper.selectPage(page, wrapper);
        IPage<FileVo> voPage = filePage.convert(FileVo::fromEntity);
        // 填充预览URL
        voPage.getRecords().forEach(vo -> {
            try {
                vo.setPreviewUrl(minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                        .bucket(minioConfig.getBucket())
                        .object(vo.getObjectName())
                        .method(Method.GET)
                        .expiry(minioConfig.getPresignedExpiry())
                        .region(getRegion())
                        .build()
                ));
            } catch (Exception e) {
                log.warn("生成预览URL失败: fileId={}", vo.getId());
            }
        });
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileVo uploadFile(MultipartFile file, Long houseId, Long noteId, Long userId) {
        String originalName = file.getOriginalFilename();
        String extension = FileUtil.extName(originalName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(400, "不支持的文件类型: " + extension + "，仅支持 jpg/png/pdf/doc/docx");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "文件大小超过5MB限制");
        }

        try {
            String objectName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            String contentType = file.getContentType();

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(contentType)
                    .build());

            HouseFile houseFile = new HouseFile();
            houseFile.setOriginalName(originalName);
            houseFile.setFileName(originalName);
            houseFile.setObjectName(objectName);
            houseFile.setExtension(extension);
            houseFile.setContentType(contentType);
            houseFile.setFilePath(objectName);
            houseFile.setFileSize(file.getSize());
            houseFile.setFileType(contentType);
            houseFile.setBucket(minioConfig.getBucket());
            houseFile.setHouseId(houseId);
            houseFile.setNoteId(noteId);
            houseFile.setUserId(userId);
            houseFile.setCreateTime(LocalDateTime.now());
            houseFileMapper.insert(houseFile);

            log.info("文件上传成功: originalName={}, objectName={}, size={}", originalName, objectName, file.getSize());
            return FileVo.fromEntity(houseFile);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件上传到MinIO失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void downloadFile(Long id, HttpServletResponse response) {
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 所有登录用户均可下载

        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(houseFile.getObjectName())
                .build())) {

            response.setContentType(houseFile.getContentType());
            response.setHeader("Content-Disposition",
                    "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(houseFile.getOriginalName(), "UTF-8"));
            org.apache.commons.io.IOUtils.copy(stream, response.getOutputStream());
            response.flushBuffer();

            log.info("文件下载成功: fileId={}, name={}", id, houseFile.getOriginalName());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件下载失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件下载失败: " + e.getMessage());
        }
    }

    @Override
    public void previewFile(Long id, HttpServletResponse response) {
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 所有登录用户均可预览

        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(houseFile.getObjectName())
                .build())) {

            response.setContentType(houseFile.getContentType());
            response.setHeader("Content-Disposition", "inline; filename*=UTF-8''" +
                    java.net.URLEncoder.encode(houseFile.getOriginalName(), "UTF-8"));
            org.apache.commons.io.IOUtils.copy(stream, response.getOutputStream());
            response.flushBuffer();

            log.info("文件预览成功: fileId={}", id);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件预览失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件预览失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long id) {
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 所有权校验：仅文件上传者本人可删除
        Long currentUserId = getCurrentUserId();
        if (!houseFile.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权限删除该文件");
        }

        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(houseFile.getObjectName())
                    .build());

            houseFileMapper.deleteById(id);

            log.info("文件删除成功: fileId={}, objectName={}", id, houseFile.getObjectName());

        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件删除失败: " + e.getMessage());
        }
    }

    @Override
    public String getPreviewUrl(Long fileId) {
        HouseFile houseFile = houseFileMapper.selectById(fileId);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(houseFile.getObjectName())
                    .method(Method.GET)
                    .expiry(minioConfig.getPresignedExpiry())
                    .region(getRegion())
                    .build()
            );
        } catch (Exception e) {
            log.error("获取预览URL失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "获取预览URL失败");
        }
    }

    private String getRegion() {
        String region = minioConfig.getRegion();
        return (region != null && !region.isBlank()) ? region : "us-east-1";
    }

    /**
     * 从 SecurityContext 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}
