package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Unit;
import com.example.smcom.service.UnitService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unit")
public class UnitController {

    @Autowired
    private UnitService unitService;

    @PostMapping
    public Result<Unit> create(@RequestBody Unit unit) {
        Unit created = unitService.create(unit);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Unit> getById(@PathVariable Long id) {
        Unit unit = unitService.getById(id);
        if (unit == null) {
            return Result.error("单元不存在");
        }
        return Result.success(unit);
    }

    @GetMapping("/list")
    public Result<PageInfo<Unit>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long buildingId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Unit> units;
        if (buildingId != null) {
            units = unitService.getByBuildingId(buildingId);
        } else {
            units = unitService.getAll();
        }
        return Result.success(new PageInfo<>(units));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Unit unit) {
        unit.setId(id);
        unitService.update(unit);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        unitService.delete(id);
        return Result.success("删除成功");
    }
}
