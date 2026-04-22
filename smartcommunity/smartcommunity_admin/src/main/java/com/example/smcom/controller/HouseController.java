package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.House;
import com.example.smcom.service.HouseService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
            @RequestParam(required = false) Long ownerId,
            // 筛选参数
            @RequestParam(required = false) String houseType,
            @RequestParam(required = false) String orientation,
            @RequestParam(required = false) Integer decoration,
            @RequestParam(required = false) BigDecimal minArea,
            @RequestParam(required = false) BigDecimal maxArea,
            @RequestParam(required = false) Integer propertyType) {
        PageHelper.startPage(pageNum, pageSize);
        List<House> houses;

        // 如果有筛选条件，使用筛选查询
        if (houseType != null || orientation != null || decoration != null
                || minArea != null || maxArea != null || propertyType != null) {
            House filter = new House();
            filter.setBuildingId(buildingId);
            filter.setCommunityId(communityId);
            filter.setOwnerId(ownerId);
            filter.setHouseType(houseType);
            filter.setOrientation(orientation);
            filter.setDecoration(decoration);
            filter.setMinArea(minArea);
            filter.setMaxArea(maxArea);
            filter.setPropertyType(propertyType);
            houses = houseService.getByFilters(filter);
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
     * 获取可租买的房屋列表（用户端使用）- 支持筛选
     */
    @GetMapping("/available")
    public Result<PageInfo<House>> getAvailable(
            @RequestParam(required = false) String houseType,
            @RequestParam(required = false) String orientation,
            @RequestParam(required = false) Integer decoration,
            @RequestParam(required = false) BigDecimal minArea,
            @RequestParam(required = false) BigDecimal maxArea) {
        House filter = new House();
        filter.setStatus(0);
        filter.setHouseType(houseType);
        filter.setOrientation(orientation);
        filter.setDecoration(decoration);
        filter.setMinArea(minArea);
        filter.setMaxArea(maxArea);
        List<House> houses = houseService.getByFilters(filter);
        return Result.success(new PageInfo<>(houses));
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
