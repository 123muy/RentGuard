package com.rentguard.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 编辑笔记请求DTO
 */
@Data
public class NoteUpdateDto {

    /** 笔记ID */
    @NotNull(message = "笔记ID不能为空")
    private Long id;

    /** 笔记标题 */
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    /** 笔记内容 */
    private String content;

    /** 笔记图片URL列表 */
    private String images;

    /** 附件URL列表 */
    private String attachments;
}