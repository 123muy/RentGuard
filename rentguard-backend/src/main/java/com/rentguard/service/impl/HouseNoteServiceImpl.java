package com.rentguard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.dto.NoteAddDto;
import com.rentguard.dto.NoteQueryDto;
import com.rentguard.dto.NoteUpdateDto;
import com.rentguard.entity.HouseInfo;
import com.rentguard.entity.HouseNote;
import com.rentguard.mapper.HouseInfoMapper;
import com.rentguard.mapper.HouseNoteMapper;
import com.rentguard.service.HouseNoteService;
import com.rentguard.vo.NoteDetailVo;
import com.rentguard.vo.NoteVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 看房笔记服务实现类
 */
@Service
public class HouseNoteServiceImpl extends ServiceImpl<HouseNoteMapper, HouseNote> implements HouseNoteService {

    private static final Logger log = LoggerFactory.getLogger(HouseNoteServiceImpl.class);
    private final HouseNoteMapper houseNoteMapper;
    private final HouseInfoMapper houseInfoMapper;

    public HouseNoteServiceImpl(HouseNoteMapper houseNoteMapper, HouseInfoMapper houseInfoMapper) {
        this.houseNoteMapper = houseNoteMapper;
        this.houseInfoMapper = houseInfoMapper;
    }

    @Override
    public IPage<NoteVo> listNotes(NoteQueryDto queryDto) {
        Page<HouseNote> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        LambdaQueryWrapper<HouseNote> wrapper = new LambdaQueryWrapper<>();

        // [问题1] 按房源ID过滤
        if (queryDto.getHouseId() != null) wrapper.eq(HouseNote::getHouseId, queryDto.getHouseId());
        if (queryDto.getUserId() != null) wrapper.eq(HouseNote::getUserId, queryDto.getUserId());
        if (StringUtils.hasText(queryDto.getKeyword())) wrapper.like(HouseNote::getTitle, queryDto.getKeyword());
        wrapper.orderByDesc(HouseNote::getCreateTime);

        IPage<HouseNote> notePage = houseNoteMapper.selectPage(page, wrapper);
        IPage<NoteVo> voPage = notePage.convert(NoteVo::fromEntity);

        // [问题2] 批量联查房源信息，填充 houseTitle / houseDistrict
        List<Long> houseIds = voPage.getRecords().stream()
                .map(NoteVo::getHouseId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (!houseIds.isEmpty()) {
            List<HouseInfo> houses = houseInfoMapper.selectBatchIds(houseIds);
            Map<Long, HouseInfo> houseMap = houses.stream()
                    .collect(Collectors.toMap(HouseInfo::getId, h -> h));
            voPage.getRecords().forEach(vo -> {
                if (vo.getHouseId() != null && houseMap.containsKey(vo.getHouseId())) {
                    HouseInfo h = houseMap.get(vo.getHouseId());
                    vo.setHouseTitle(h.getTitle());
                    vo.setHouseDistrict(h.getDistrict());
                }
            });
        }
        return voPage;
    }

    @Override
    public NoteDetailVo getDetail(Long id) {
        HouseNote note = houseNoteMapper.selectById(id);
        if (note == null) throw new BusinessException(404, "笔记不存在");
        return NoteDetailVo.fromEntity(note);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NoteDetailVo addNote(NoteAddDto addDto, Long userId) {
        HouseNote note = new HouseNote();
        note.setHouseId(addDto.getHouseId());
        note.setTitle(addDto.getTitle());
        note.setContent(addDto.getContent());
        note.setImages(addDto.getImages());
        note.setAttachments(addDto.getAttachments());
        note.setUserId(userId);
        note.setCreateTime(LocalDateTime.now());
        note.setUpdateTime(LocalDateTime.now());
        houseNoteMapper.insert(note);
        log.info("笔记添加成功: noteId={}", note.getId());
        return NoteDetailVo.fromEntity(note);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NoteDetailVo updateNote(NoteUpdateDto updateDto, Long userId) {
        HouseNote note = houseNoteMapper.selectById(updateDto.getId());
        if (note == null) throw new BusinessException(404, "笔记不存在");
        if (!note.getUserId().equals(userId)) throw new BusinessException(403, "无权修改");

        if (updateDto.getTitle() != null) note.setTitle(updateDto.getTitle());
        if (updateDto.getContent() != null) note.setContent(updateDto.getContent());
        if (updateDto.getImages() != null) note.setImages(updateDto.getImages());
        if (updateDto.getAttachments() != null) note.setAttachments(updateDto.getAttachments());
        note.setUpdateTime(LocalDateTime.now());
        houseNoteMapper.updateById(note);
        log.info("笔记更新成功: noteId={}", note.getId());
        return NoteDetailVo.fromEntity(note);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNote(Long id, Long userId) {
        HouseNote note = houseNoteMapper.selectById(id);
        if (note == null) throw new BusinessException(404, "笔记不存在");
        if (!note.getUserId().equals(userId)) throw new BusinessException(403, "无权删除");
        houseNoteMapper.deleteById(id);
        log.info("笔记已删除: noteId={}", id);
    }
}
