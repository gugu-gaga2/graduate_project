package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Building;
import com.example.smcom.service.BuildingService;
import com.example.smcom.service.HouseService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/building")
public class BuildingController {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private HouseService houseService;

    @PostMapping
    public Result<Building> create(@RequestBody Building building) {
        Building created = buildingService.create(building);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Building> getById(@PathVariable Long id) {
        Building building = buildingService.getById(id);
        if (building == null) {
            return Result.error("楼栋不存在");
        }
        return Result.success(building);
    }

    @GetMapping("/list")
    public Result<PageInfo<Building>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long communityId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Building> buildings;
        if (communityId != null) {
            buildings = buildingService.getByCommunityId(communityId);
        } else {
            buildings = buildingService.getAll();
        }
        return Result.success(new PageInfo<>(buildings));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Building building) {
        building.setId(id);
        buildingService.update(building);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        buildingService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 根据楼栋信息批量生成房屋
     */
    @PostMapping("/{id}/generate-houses")
    public Result<String> generateHouses(@PathVariable Long id) {
        int count = houseService.batchCreateByBuilding(id);
        return Result.success("成功生成 " + count + " 套房屋");
    }
}
