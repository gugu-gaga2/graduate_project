package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Community;
import com.example.smcom.service.CommunityService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/community")
public class CommunityController {

    @Autowired
    private CommunityService communityService;

    @PostMapping
    public Result<Community> create(@RequestBody Community community) {
        Community created = communityService.create(community);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Community> getById(@PathVariable Long id) {
        Community community = communityService.getById(id);
        if (community == null) {
            return Result.error("社区不存在");
        }
        return Result.success(community);
    }

    @GetMapping("/list")
    public Result<PageInfo<Community>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Community> communities;
        if (status != null) {
            communities = communityService.getByStatus(status);
        } else {
            communities = communityService.getAll();
        }
        return Result.success(new PageInfo<>(communities));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Community community) {
        community.setId(id);
        communityService.update(community);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        communityService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        communityService.delete(id);
        return Result.success("删除成功");
    }
}
