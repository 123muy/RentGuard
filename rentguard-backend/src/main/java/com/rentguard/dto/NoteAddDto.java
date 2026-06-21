package com.rentguard.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增笔记请求DTO
 */
@Data
public class NoteAddDto {

    /** 关联房源ID（选填，用户可从下拉选择器选择或直接留空） */
    private Long houseId;

    /** 笔记标题 */
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    /** 笔记内容（CKEditor HTML富文本），支持图片和附件 */
    private String content;

    /** 笔记内嵌图片URL列表，JSON数组格式 */
    private String images;

    /** 附件URL列表，JSON数组格式 */
    private String attachments;
}
