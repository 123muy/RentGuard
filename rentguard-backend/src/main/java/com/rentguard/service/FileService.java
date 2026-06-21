package com.rentguard.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentguard.entity.HouseFile;
import com.rentguard.vo.FileVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件管理服务接口
 */
public interface FileService {

    FileVo uploadFile(MultipartFile file, Long houseId, Long noteId, Long userId) throws IOException;

    void downloadFile(Long id, HttpServletResponse response) throws IOException;

    void previewFile(Long id, HttpServletResponse response) throws IOException;

    void deleteFile(Long id) throws IOException;

    String getPreviewUrl(Long fileId);

    IPage<FileVo> listFiles(Page<HouseFile> page, Long houseId, Long noteId, Long userId);
}