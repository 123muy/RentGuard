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
 * 看房笔记业务实现类 HouseNoteServiceImpl
 * 实现 HouseNoteService 接口，管理用户看房笔记：
 * 1. 多条件分页查询笔记，批量联查房源名称、区域，避免N+1查询性能问题
 * 2. 查询单条笔记完整详情
 * 3. 新增/修改/删除笔记，做笔记归属人权限校验（仅本人可操作）
 * 4. 事务保证增删改操作数据一致性
 * 关联两张表：house_note（笔记主表）、house_info（房源表）
 */
@Service
public class HouseNoteServiceImpl extends ServiceImpl<HouseNoteMapper, HouseNote> implements HouseNoteService {

    private static final Logger log = LoggerFactory.getLogger(HouseNoteServiceImpl.class);

    private final HouseNoteMapper houseNoteMapper;
    private final HouseInfoMapper houseInfoMapper;

    // 构造函数注入两个Mapper
    public HouseNoteServiceImpl(HouseNoteMapper houseNoteMapper, HouseInfoMapper houseInfoMapper) {
        this.houseNoteMapper = houseNoteMapper;
        this.houseInfoMapper = houseInfoMapper;
    }

    /**
     * 分页查询看房笔记列表（核心优化：批量联查房源，解决N+1）
     * @param queryDto 分页筛选条件：页码、页大小、房源ID、用户ID、关键词
     * @return 分页NoteVo，携带房源标题、房源区域
     */
    @Override
    public IPage<NoteVo> listNotes(NoteQueryDto queryDto) {
        // 1. 创建分页对象，接收前端分页参数
        Page<HouseNote> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        // 2. 构建安全Lambda查询条件
        LambdaQueryWrapper<HouseNote> wrapper = new LambdaQueryWrapper<>();

        if (queryDto.getHouseId() != null) wrapper.eq(HouseNote::getHouseId, queryDto.getHouseId());
        if (queryDto.getUserId() != null) wrapper.eq(HouseNote::getUserId, queryDto.getUserId());
        // 关键词模糊匹配笔记标题
        if (StringUtils.hasText(queryDto.getKeyword())) wrapper.like(HouseNote::getTitle, queryDto.getKeyword());
        wrapper.orderByDesc(HouseNote::getCreateTime);

        // 3. 分页查询笔记主表数据
        IPage<HouseNote> notePage = houseNoteMapper.selectPage(page, wrapper);
        // 数据库实体HouseNote 转为前端列表展示VO NoteVo
        IPage<NoteVo> voPage = notePage.convert(NoteVo::fromEntity);

        // ========== 性能优化：批量查询房源信息，避免循环单条查库（N+1问题） ==========
        // 提取当前分页所有不重复的房源ID
        List<Long> houseIds = voPage.getRecords().stream()
                .map(NoteVo::getHouseId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 存在房源ID则批量一次性查询所有房源
        if (!houseIds.isEmpty()) {
            List<HouseInfo> houses = houseInfoMapper.selectBatchIds(houseIds);
            // 将房源列表转为Map<房源ID, 房源实体>，方便快速匹配
            Map<Long, HouseInfo> houseMap = houses.stream()
                    .collect(Collectors.toMap(HouseInfo::getId, h -> h));
            // 遍历笔记VO，填充房源标题、区域到返回对象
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

    /**
     * 根据笔记ID查询笔记完整详情
     * @param id 笔记主键ID
     * @return NoteDetailVo 笔记完整信息（含图片、附件等）
     */
    @Override
    public NoteDetailVo getDetail(Long id) {
        HouseNote note = houseNoteMapper.selectById(id);
        // 笔记不存在抛出404异常
        if (note == null) throw new BusinessException(404, "笔记不存在");
        return NoteDetailVo.fromEntity(note);
    }

    /**
     * 新增看房笔记
     * @Transactional 任意异常全部回滚，保证插入原子性
     * @param addDto 前端新增笔记入参
     * @param userId 当前登录用户ID，标记笔记归属人
     * @return 新增完成的笔记详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NoteDetailVo addNote(NoteAddDto addDto, Long userId) {
        HouseNote note = new HouseNote();
        // 赋值前端传入参数
        note.setHouseId(addDto.getHouseId());
        note.setTitle(addDto.getTitle());
        note.setContent(addDto.getContent());
        note.setImages(addDto.getImages());
        note.setAttachments(addDto.getAttachments());
        // 绑定笔记所属用户ID
        note.setUserId(userId);
        note.setCreateTime(LocalDateTime.now());
        note.setUpdateTime(LocalDateTime.now());
        // 插入数据库笔记表
        houseNoteMapper.insert(note);
        log.info("笔记添加成功: noteId={}", note.getId());
        return NoteDetailVo.fromEntity(note);
    }

    /**
     * 修改笔记，带归属权限校验
     * @Transactional 修改失败自动回滚
     * @param updateDto 前端修改笔记入参
     * @param userId 当前登录用户ID
     * @return 修改后完整笔记VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NoteDetailVo updateNote(NoteUpdateDto updateDto, Long userId) {
        // 根据ID查询原笔记
        HouseNote note = houseNoteMapper.selectById(updateDto.getId());
        if (note == null) throw new BusinessException(404, "笔记不存在");
        // 权限校验：仅笔记创建人可以修改，非本人抛出403无权限
        if (!note.getUserId().equals(userId)) throw new BusinessException(403, "无权修改");

        // 只更新前端有传入的字段，避免空值覆盖数据库原有数据
        if (updateDto.getTitle() != null) note.setTitle(updateDto.getTitle());
        if (updateDto.getContent() != null) note.setContent(updateDto.getContent());
        if (updateDto.getImages() != null) note.setImages(updateDto.getImages());
        if (updateDto.getAttachments() != null) note.setAttachments(updateDto.getAttachments());
        // 刷新更新时间
        note.setUpdateTime(LocalDateTime.now());
        // 执行数据库更新
        houseNoteMapper.updateById(note);
        log.info("笔记更新成功: noteId={}", note.getId());
        return NoteDetailVo.fromEntity(note);
    }

    /**
     * 删除笔记，归属人权限校验
     * @Transactional 删除异常回滚
     * @param id 笔记ID
     * @param userId 当前登录用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNote(Long id, Long userId) {
        HouseNote note = houseNoteMapper.selectById(id);
        if (note == null) throw new BusinessException(404, "笔记不存在");
        // 仅笔记创建人可删除
        if (!note.getUserId().equals(userId)) throw new BusinessException(403, "无权删除");
        // 物理删除笔记记录
        houseNoteMapper.deleteById(id);
        log.info("笔记已删除: noteId={}", id);
    }
}