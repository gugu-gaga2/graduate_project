package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Notice;
import com.example.smcom.service.NoticeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @PostMapping
    public Result<Notice> create(@RequestBody Notice notice) {
        Notice created = noticeService.create(notice);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        return Result.success(notice);
    }

    @GetMapping("/list")
    public Result<PageInfo<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer noticeType) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> notices;
        if (status != null) {
            notices = noticeService.getByStatusAndType(status, noticeType);
        } else {
            notices = noticeService.getAll();
        }
        return Result.success(new PageInfo<>(notices));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.update(notice);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/publish")
    public Result<String> publish(@PathVariable Long id,
                                   @RequestParam Long adminId,
                                   @RequestParam String adminName) {
        noticeService.publish(id, adminId, adminName);
        return Result.success("发布成功");
    }

    @PutMapping("/{id}/withdraw")
    public Result<String> withdraw(@PathVariable Long id) {
        noticeService.withdraw(id);
        return Result.success("已撤回");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("draft", noticeService.countByStatus(0));
        stats.put("published", noticeService.countByStatus(1));
        stats.put("withdrawn", noticeService.countByStatus(2));
        return Result.success(stats);
    }
}
