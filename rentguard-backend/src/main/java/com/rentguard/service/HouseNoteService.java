package com.rentguard.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rentguard.dto.NoteAddDto;
import com.rentguard.dto.NoteQueryDto;
import com.rentguard.dto.NoteUpdateDto;
import com.rentguard.entity.HouseNote;
import com.rentguard.vo.NoteDetailVo;
import com.rentguard.vo.NoteVo;

/**
 * 看房笔记服务接口
 */
public interface HouseNoteService extends IService<HouseNote> {

    IPage<NoteVo> listNotes(NoteQueryDto queryDto);

    NoteDetailVo getDetail(Long id);

    NoteDetailVo addNote(NoteAddDto addDto, Long userId);

    NoteDetailVo updateNote(NoteUpdateDto updateDto, Long userId);

    void deleteNote(Long id, Long userId);
}