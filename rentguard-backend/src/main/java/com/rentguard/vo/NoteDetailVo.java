package com.rentguard.vo;

import com.rentguard.entity.HouseNote;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 笔记详情VO（含富文本内容）
 */
@Data
public class NoteDetailVo {
    private Long id;
    private String title;
    private String content;
    private String images;
    private String attachments;
    private Long houseId;
    private Long userId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static NoteDetailVo fromEntity(HouseNote note) {
        NoteDetailVo vo = new NoteDetailVo();
        vo.setId(note.getId());
        vo.setTitle(note.getTitle());
        vo.setContent(note.getContent());
        vo.setImages(note.getImages());
        vo.setAttachments(note.getAttachments());
        vo.setHouseId(note.getHouseId());
        vo.setUserId(note.getUserId());
        vo.setCreateTime(note.getCreateTime());
        vo.setUpdateTime(note.getUpdateTime());
        return vo;
    }
}