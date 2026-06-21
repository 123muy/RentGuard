package com.rentguard.dto;

import lombok.Data;

/**
 * 笔记查询请求DTO
 */
@Data
public class NoteQueryDto {

    /** 当前页码，默认1 */
    private Integer pageNum = 1;

    /** 每页条数，默认10 */
    private Integer pageSize = 10;

    /** 关联房源ID，按房源筛选笔记 */
    private Long houseId;

    /** 用户ID，查看指定用户的笔记 */
    private Long userId;

    /** 标题关键词搜索 */
    private String keyword;
}