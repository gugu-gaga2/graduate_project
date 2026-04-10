package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.House;
import com.example.smcom.service.HouseService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/house")
public class HouseController {

    @Autowired
    private HouseService houseService;

    @PostMapping
    public Result<House> create(@RequestBody House house) {
        House created = houseService.create(house);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<House> getById(@PathVariable Long id) {
        House house = houseService.getById(id);
        if (house == null) {
            return Result.error("房屋不存在");
        }
        return Result.success(house);
    }

    @GetMapping("/list")
    public Result<PageInfo<House>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long unitId,
            @RequestParam(required = false) Long ownerId) {
        PageHelper.startPage(pageNum, pageSize);
        List<House> houses;
        if (unitId != null) {
            houses = houseService.getByUnitId(unitId);
        } else if (buildingId != null) {
            houses = houseService.getByBuildingId(buildingId);
        } else if (communityId != null) {
            houses = houseService.getByCommunityId(communityId);
        } else if (ownerId != null) {
            houses = houseService.getByOwnerId(ownerId);
        } else {
            houses = houseService.getAll();
        }
        return Result.success(new PageInfo<>(houses));
    }

    /**
     * 获取可租买的房屋列表（用户端使用）
     */
    @GetMapping("/available")
    public Result<List<House>> getAvailable() {
        List<House> houses = houseService.getAvailable();
        return Result.success(houses);
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody House house) {
        house.setId(id);
        houseService.update(house);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        houseService.delete(id);
        return Result.success("删除成功");
    }
}
