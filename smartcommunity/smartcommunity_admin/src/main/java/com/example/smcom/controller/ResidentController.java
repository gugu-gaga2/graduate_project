package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Resident;
import com.example.smcom.service.ResidentService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resident")
public class ResidentController {

    @Autowired
    private ResidentService residentService;

    @PostMapping
    public Result<Resident> create(@RequestBody Resident resident) {
        Resident created = residentService.create(resident);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Resident> getById(@PathVariable Long id) {
        Resident resident = residentService.getById(id);
        if (resident == null) {
            return Result.error("居民不存在");
        }
        return Result.success(resident);
    }

    @GetMapping("/list")
    public Result<PageInfo<Resident>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long houseId,
            @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Resident> residents;
        if (houseId != null) {
            residents = residentService.getByHouseId(houseId);
        } else if (communityId != null) {
            residents = residentService.getByCommunityId(communityId);
        } else if (name != null && !name.isEmpty()) {
            residents = residentService.getByName(name);
        } else {
            residents = residentService.getAll();
        }
        return Result.success(new PageInfo<>(residents));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Resident resident) {
        resident.setId(id);
        residentService.update(resident);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        residentService.delete(id);
        return Result.success("删除成功");
    }
}
