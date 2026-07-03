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
 * 文件服务实现类 FileServiceImpl
 * 实现 FileService 接口，处理房源/笔记附件的上传、分页查询、预览、下载、删除全套逻辑
 * 底层存储依赖 MinIO 对象存储，数据库 HouseFile 表记录文件元数据
 * 包含文件格式校验、大小限制、文件归属权限校验、事务回滚、临时签名URL生成
 */
@Service
public class FileServiceImpl extends ServiceImpl<HouseFileMapper, HouseFile> implements FileService {

    private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);

    // 允许上传的文件后缀白名单
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "pdf", "doc", "docx");
    // 单文件最大限制：5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final HouseFileMapper houseFileMapper;
    // MinIO客户端，操作对象存储（上传/删除/读取文件流/生成临时链接）
    private final MinioClient minioClient;
    // MinIO配置读取类，读取桶名、过期时间、区域等yml配置
    private final MinioConfig minioConfig;

    // 构造函数注入依赖（Spring推荐方式，无循环依赖隐患）
    public FileServiceImpl(HouseFileMapper houseFileMapper, MinioClient minioClient, MinioConfig minioConfig) {
        this.houseFileMapper = houseFileMapper;
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }

    /**
     * 分页查询文件列表
     * @param page 分页对象，当前页、每页条数
     * @param houseId 房源ID（筛选房源附件，可为null）
     * @param noteId 笔记ID（筛选笔记附件，可为null）
     * @param userId 上传人ID
     * @return 分页FileVo，携带临时预览签名URL
     */
    @Override
    public IPage<FileVo> listFiles(Page<HouseFile> page, Long houseId, Long noteId, Long userId) {
        // 构建MyBatis-Plus条件构造器
        LambdaQueryWrapper<HouseFile> wrapper = new LambdaQueryWrapper<>();

        if (houseId != null) wrapper.eq(HouseFile::getHouseId, houseId);
        if (noteId != null) wrapper.eq(HouseFile::getNoteId, noteId);
        // 按创建时间倒序，新文件在前
        wrapper.orderByDesc(HouseFile::getCreateTime);
        // 分页查询数据库文件元数据
        IPage<HouseFile> filePage = houseFileMapper.selectPage(page, wrapper);
        // 实体转VO（HouseFile -> FileVo）
        IPage<FileVo> voPage = filePage.convert(FileVo::fromEntity);

        // 遍历分页数据，给每个文件生成MinIO临时预览URL
        voPage.getRecords().forEach(vo -> {
            try {
                // 生成带时效的GET访问签名链接
                vo.setPreviewUrl(minioClient.getPresignedObjectUrl(
                        GetPresignedObjectUrlArgs.builder()
                                .bucket(minioConfig.getBucket()) // 存储桶
                                .object(vo.getObjectName())      // MinIO内唯一文件名
                                .method(Method.GET)              // 请求方式：读取
                                .expiry(minioConfig.getPresignedExpiry()) // 链接有效时长（秒）
                                .region(getRegion())            // 存储区域，解决签名403
                                .build()
                ));
            } catch (Exception e) {
                log.warn("生成预览URL失败: fileId={}", vo.getId());
            }
        });
        return voPage;
    }

    /**
     * 文件上传接口
     * @Transactional：方法出现任意异常，数据库插入记录回滚
     * @param file 前端上传的文件流
     * @param houseId 关联房源ID（可为null）
     * @param noteId 关联笔记ID（可为null）
     * @param userId 当前上传登录用户ID
     * @return 封装文件信息的FileVo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileVo uploadFile(MultipartFile file, Long houseId, Long noteId, Long userId) {
        // 原始文件名
        String originalName = file.getOriginalFilename();
        // Hutool工具截取文件后缀，统一小写
        String extension = FileUtil.extName(originalName).toLowerCase();

        // 校验文件后缀是否在白名单
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(400, "不支持的文件类型: " + extension + "，仅支持 jpg/png/pdf/doc/docx");
        }
        // 校验文件大小，超过5MB直接报错
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "文件大小超过5MB限制");
        }

        try {
            // 生成UUID唯一文件名，避免重名覆盖文件
            String objectName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            // 文件MIME类型（image/png、application/pdf等）
            String contentType = file.getContentType();

            // 1. 上传文件二进制流到MinIO对象存储
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(contentType)
                    .build());

            // 2. 封装文件元数据，存入数据库house_file表
            HouseFile houseFile = new HouseFile();
            houseFile.setOriginalName(originalName);    // 用户本地原始文件名
            houseFile.setFileName(originalName);
            houseFile.setObjectName(objectName);        // MinIO存储唯一文件名
            houseFile.setExtension(extension);          // 文件后缀
            houseFile.setContentType(contentType);
            houseFile.setFilePath(objectName);
            houseFile.setFileSize(file.getSize());
            houseFile.setFileType(contentType);
            houseFile.setBucket(minioConfig.getBucket());// 存储桶名称
            houseFile.setHouseId(houseId);
            houseFile.setNoteId(noteId);
            houseFile.setUserId(userId);
            houseFile.setCreateTime(LocalDateTime.now());
            houseFileMapper.insert(houseFile);

            log.info("文件上传成功: originalName={}, objectName={}, size={}", originalName, objectName, file.getSize());
            // 数据库实体转为VO返回前端
            return FileVo.fromEntity(houseFile);

        } catch (BusinessException e) {
            // 业务自定义异常直接向上抛出
            throw e;
        } catch (Exception e) {
            log.error("文件上传到MinIO失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 文件下载：直接返回二进制流给浏览器，弹窗下载
     * @param id 文件数据库主键ID
     * @param response 响应输出流
     */
    @Override
    public void downloadFile(Long id, HttpServletResponse response) {
        // 根据ID查询文件元数据
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 权限说明：当前逻辑所有登录用户均可下载，如需限制可增加归属校验

        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(houseFile.getObjectName())
                .build())) {

            // 设置响应文件类型
            response.setContentType(houseFile.getContentType());
            // 设置下载头：attachment代表下载附件，编码防止中文文件名乱码
            response.setHeader("Content-Disposition",
                    "attachment; filename*=UTF-8''" + java.net.URLEncoder.encode(houseFile.getOriginalName(), "UTF-8"));
            // 拷贝MinIO文件流到Http响应输出流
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

    /**
     * 文件在线预览：浏览器直接打开图片/PDF，不触发下载弹窗
     * @param id 文件ID
     * @param response 输出流
     */
    @Override
    public void previewFile(Long id, HttpServletResponse response) {
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 权限：所有登录用户可预览

        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(houseFile.getObjectName())
                .build())) {

            response.setContentType(houseFile.getContentType());
            // inline：在线预览，不弹出下载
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

    /**
     * 删除文件：同时删除MinIO存储文件 + 数据库记录
     * @Transactional：删除任意一步失败，整体回滚
     * @param id 文件主键ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long id) {
        HouseFile houseFile = houseFileMapper.selectById(id);
        if (houseFile == null) {
            throw new BusinessException(404, "文件不存在");
        }

        // 权限校验：仅文件上传本人可以删除，其他人403无权限
        Long currentUserId = getCurrentUserId();
        if (!houseFile.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权限删除该文件");
        }

        try {
            // 1. 删除MinIO服务器上的物理文件
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(houseFile.getObjectName())
                    .build());
            // 2. 删除数据库文件记录
            houseFileMapper.deleteById(id);

            log.info("文件删除成功: fileId={}, objectName={}", id, houseFile.getObjectName());

        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            throw new BusinessException(500, "文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 根据文件ID获取临时签名预览URL（给前端展示图片用）
     * @param fileId 文件数据库ID
     * @return 带时效的访问链接
     */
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

    /**
     * 私有工具方法：获取MinIO区域region，空值兜底默认us-east-1
     * 解决签名URL校验失败403问题，和MinioClientBeanConfig逻辑统一
     */
    private String getRegion() {
        String region = minioConfig.getRegion();
        return (region != null && !region.isBlank()) ? region : "us-east-1";
    }

    /**
     * 私有工具方法：从SpringSecurity上下文获取当前登录用户ID
     * 过滤器校验Token成功后会把userId存入Security上下文
     * @return 当前登录用户userId
     * @throws BusinessException 未登录抛出401
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}