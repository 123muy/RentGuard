package com.rentguard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentguard.dto.NoteQueryDto;
import com.rentguard.entity.HouseNote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 看房笔记 Mapper 接口
 */
@Mapper
public interface HouseNoteMapper extends BaseMapper<HouseNote> {

    /**
     * 分页条件查询笔记列表
     */
    IPage<HouseNote> selectPageWithCondition(Page<HouseNote> page, @Param("query") NoteQueryDto queryDto);
}
