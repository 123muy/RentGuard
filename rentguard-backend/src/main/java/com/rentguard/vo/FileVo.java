package com.rentguard.vo;

import com.rentguard.entity.HouseFile;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息VO
 */
@Data
public class FileVo {
    private Long id;
    private String originalName;
    private String objectName;
    private String extension;
    private String contentType;
    private Long fileSize;
    private String fileSizeFormatted;
    private String fileType;
    private String previewUrl;
    private Long houseId;
    private Long noteId;
    private Long userId;
    private LocalDateTime createTime;

    public static FileVo fromEntity(HouseFile file) {
        FileVo vo = new FileVo();
        vo.setId(file.getId());
        vo.setOriginalName(file.getOriginalName());
        vo.setObjectName(file.getObjectName());
        vo.setExtension(file.getExtension());
        vo.setContentType(file.getContentType());
        vo.setFileSize(file.getFileSize());
        vo.setFileType(file.getFileType());
        vo.setHouseId(file.getHouseId());
        vo.setNoteId(file.getNoteId());
        vo.setUserId(file.getUserId());
        vo.setCreateTime(file.getCreateTime());
        // 格式化文件大小
        if (file.getFileSize() != null) {
            long size = file.getFileSize();
            if (size < 1024) {
                vo.setFileSizeFormatted(size + "B");
            } else if (size < 1024 * 1024) {
                vo.setFileSizeFormatted(String.format("%.1fKB", size / 1024.0));
            } else {
                vo.setFileSizeFormatted(String.format("%.1fMB", size / (1024.0 * 1024.0)));
            }
        }
        return vo;
    }
}
