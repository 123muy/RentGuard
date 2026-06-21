package com.rentguard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 看房笔记实体类
 * 对应数据库表 house_note
 */
@Data
@TableName("house_note")
public class HouseNote {

    /** 笔记ID（主键，雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关联房源ID */
    private Long houseId;

    /** 笔记标题 */
    private String title;

    /** 富文本内容（CKEditor HTML） */
    private String content;

    /** 笔记中包含的图片URL列表（JSON数组字符串） */
    private String images;

    /** 笔记中包含的附件URL列表（JSON数组字符串） */
    private String attachments;

    /** 创建用户ID */
    private Long userId;

    /** 创建时间（自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除：0-未删除，1-已删除 */
    @TableLogic
    private Integer deleted;
}
