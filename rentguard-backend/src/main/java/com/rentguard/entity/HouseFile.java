package com.rentguard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 房源文件实体类
 * 对应数据库表 house_file
 */
@Data
@TableName("house_file")
public class HouseFile {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String fileName;

    private String originalName;

    private String objectName;

    private String extension;

    private String contentType;

    private String filePath;

    private Long fileSize;

    private String fileType;

    private String bucket;

    private Long houseId;

    private Long noteId;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}