package com.rentguard.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentguard.annotation.OperationLog;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.result.Result;
import com.rentguard.dto.NoteAddDto;
import com.rentguard.dto.NoteQueryDto;
import com.rentguard.dto.NoteUpdateDto;
import com.rentguard.service.HouseNoteService;
import com.rentguard.vo.NoteDetailVo;
import com.rentguard.vo.NoteVo;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 看房笔记控制器
 * 处理看房笔记的CRUD操作，支持CKEditor5富文本存储
 */
@RestController
@RequestMapping("/note")
public class HouseNoteController {

    private static final Logger log = LoggerFactory.getLogger(HouseNoteController.class);

    private final HouseNoteService houseNoteService;

    public HouseNoteController(HouseNoteService houseNoteService) {
        this.houseNoteService = houseNoteService;
    }

    /**
     * 分页查询笔记列表
     * GET /api/note
     */
    @GetMapping
    public Result<IPage<NoteVo>> list(NoteQueryDto queryDto) {
        IPage<NoteVo> page = houseNoteService.listNotes(queryDto);
        return Result.success(page);
    }

    /**
     * 查看笔记详情（含富文本内容）
     * GET /api/note/{id}
     */
    @GetMapping("/{id}")
    public Result<NoteDetailVo> detail(@PathVariable Long id) {
        NoteDetailVo detailVo = houseNoteService.getDetail(id);
        return Result.success(detailVo);
    }

    /**
     * 新增笔记
     * POST /api/note
     */
    @OperationLog("新增笔记")
    @PostMapping
    public Result<NoteDetailVo> add(@Valid @RequestBody NoteAddDto addDto) {
        Long userId = getCurrentUserId();
        NoteDetailVo detailVo = houseNoteService.addNote(addDto, userId);
        log.info("用户{}新增笔记成功，笔记ID：{}", userId, detailVo.getId());
        return Result.success("笔记添加成功", detailVo);
    }

    /**
     * 编辑笔记
     * PUT /api/note
     */
    @OperationLog("编辑笔记")
    @PutMapping
    public Result<NoteDetailVo> update(@Valid @RequestBody NoteUpdateDto updateDto) {
        Long userId = getCurrentUserId();
        NoteDetailVo detailVo = houseNoteService.updateNote(updateDto, userId);
        return Result.success("笔记更新成功", detailVo);
    }

    /**
     * 删除笔记
     * DELETE /api/note/{id}
     */
    @OperationLog("删除笔记")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        houseNoteService.deleteNote(id, userId);
        return Result.success("笔记已删除");
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}