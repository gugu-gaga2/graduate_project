package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.ParkingSpace;
import com.example.smcom.service.ParkingSpaceService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parking/space")
public class ParkingSpaceController {

    @Autowired
    private ParkingSpaceService parkingSpaceService;

    @PostMapping
    public Result<ParkingSpace> create(@RequestBody ParkingSpace space) {
        ParkingSpace created = parkingSpaceService.create(space);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<ParkingSpace> getById(@PathVariable Long id) {
        ParkingSpace space = parkingSpaceService.getById(id);
        if (space == null) {
            return Result.error("车位不存在");
        }
        return Result.success(space);
    }

    @GetMapping("/list")
    public Result<PageInfo<ParkingSpace>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long ownerId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ParkingSpace> spaces;
        if (status != null) {
            spaces = parkingSpaceService.getByStatus(status);
        } else if (ownerId != null) {
            spaces = parkingSpaceService.getByOwnerId(ownerId);
        } else {
            spaces = parkingSpaceService.getAll();
        }
        return Result.success(new PageInfo<>(spaces));
    }

    /**
     * 获取可申请车位列表（普通用户使用）
     * status=0 表示空闲可租/可售
     * @param type 筛选类型：rent-租赁，buy-购买，空-全部
     */
    @GetMapping("/available")
    public Result<List<ParkingSpace>> getAvailable(@RequestParam(required = false) String type) {
        List<ParkingSpace> spaces = parkingSpaceService.getByStatus(0);
        // 根据类型筛选
        if (type != null && !type.isEmpty()) {
            spaces = spaces.stream().filter(space -> {
                if ("rent".equals(type)) {
                    // 租赁：有租金
                    return space.getRentPrice() != null && space.getRentPrice().compareTo(java.math.BigDecimal.ZERO) > 0;
                } else if ("buy".equals(type)) {
                    // 购买：有售价
                    return space.getPrice() != null && space.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0;
                }
                return true;
            }).collect(java.util.stream.Collectors.toList());
        }
        return Result.success(spaces);
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody ParkingSpace space) {
        space.setId(id);
        parkingSpaceService.update(space);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        parkingSpaceService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        parkingSpaceService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("available", parkingSpaceService.countByStatus(0));
        stats.put("rented", parkingSpaceService.countByStatus(1));
        stats.put("sold", parkingSpaceService.countByStatus(2));
        stats.put("maintenance", parkingSpaceService.countByStatus(3));
        return Result.success(stats);
    }
}
