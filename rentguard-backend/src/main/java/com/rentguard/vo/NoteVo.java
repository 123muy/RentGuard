package com.rentguard.vo;

import com.rentguard.entity.HouseNote;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 笔记列表VO
 */
@Data
public class NoteVo {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String images;
    private Long houseId;
    private String houseTitle;
    private String houseDistrict;
    private Long userId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static NoteVo fromEntity(HouseNote note) {
        NoteVo vo = new NoteVo();
        vo.setId(note.getId());
        vo.setTitle(note.getTitle());
        vo.setContent(note.getContent());
        vo.setImages(note.getImages());
        vo.setHouseId(note.getHouseId());
        vo.setUserId(note.getUserId());
        vo.setCreateTime(note.getCreateTime());
        vo.setUpdateTime(note.getUpdateTime());
        // 内容摘要：去除HTML标签，截取前60字符
        if (note.getContent() != null) {
            String plain = note.getContent().replaceAll("<[^>]+>", "").replaceAll("&nbsp;", " ").trim();
            vo.setSummary(plain.length() > 60 ? plain.substring(0, 60) + "..." : plain);
        }
        return vo;
    }
}
