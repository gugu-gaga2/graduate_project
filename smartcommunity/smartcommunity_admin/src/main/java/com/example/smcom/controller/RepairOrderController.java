package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.pojo.RepairOrder;
import com.example.smcom.service.RepairOrderService;
import com.example.smcom.util.JwtUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
public class RepairOrderController {

    @Autowired
    private RepairOrderService repairOrderService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<RepairOrder> create(@RequestBody RepairOrder order,
                                       @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取当前登录用户ID
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        String customerName = jwtUtil.getUserNameFromToken(token);
        order.setCustomerId(customerId);
        order.setCustomerName(customerName);
        
        RepairOrder created = repairOrderService.createOrder(order);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<RepairOrder> getById(@PathVariable Long id) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/list")
    public Result<PageInfo<RepairOrder>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long customerId) {
        PageHelper.startPage(pageNum, pageSize);
        List<RepairOrder> orders;
        if (status != null) {
            orders = repairOrderService.getByStatus(status);
        } else if (customerId != null) {
            orders = repairOrderService.getByCustomerId(customerId);
        } else {
            orders = repairOrderService.getAll();
        }
        return Result.success(new PageInfo<>(orders));
    }

    /**
     * 获取当前用户的报修记录（普通用户使用）
     */
    @GetMapping("/my-list")
    public Result<PageInfo<RepairOrder>> getMyList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token中获取当前登录用户ID
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        
        PageHelper.startPage(pageNum, pageSize);
        List<RepairOrder> orders = repairOrderService.getByCustomerId(customerId);
        return Result.success(new PageInfo<>(orders));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody RepairOrder order) {
        order.setId(id);
        repairOrderService.updateOrder(order);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/assign")
    public Result<String> assign(@PathVariable Long id,
                                  @RequestParam Long assigneeId,
                                  @RequestParam String assigneeName) {
        repairOrderService.assignOrder(id, assigneeId, assigneeName);
        return Result.success("指派成功");
    }

    @PutMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id, @RequestParam String repairResult) {
        repairOrderService.completeOrder(id, repairResult);
        return Result.success("已完成");
    }

    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id) {
        repairOrderService.cancelOrder(id);
        return Result.success("已取消");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        repairOrderService.deleteOrder(id);
        return Result.success("删除成功");
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pending", repairOrderService.countByStatus(0));
        stats.put("processing", repairOrderService.countByStatus(1));
        stats.put("completed", repairOrderService.countByStatus(2));
        stats.put("cancelled", repairOrderService.countByStatus(4));
        return Result.success(stats);
    }

    /**
     * 获取物业人员被指派的工作列表（工作人员端）
     * @param token 登录Token
     */
    @GetMapping("/worker/tasks")
    public Result<List<RepairOrder>> getWorkerTasks(
            @RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        List<RepairOrder> tasks = repairOrderService.getByAssigneeId(customerId);
        return Result.success(tasks);
    }

    /**
     * 物业人员完成任务
     * @param id 工单ID
     * @param repairResult 维修结果
     * @param token 登录Token
     */
    @PutMapping("/worker/complete/{id}")
    public Result<String> workerComplete(
            @PathVariable Long id,
            @RequestParam String repairResult,
            @RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "请先登录");
        }
        // 验证是否是当前工单的指派人
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        Long customerId = jwtUtil.getUserIdFromToken(token);
        if (!customerId.equals(order.getAssigneeId())) {
            return Result.error("您不是该工单的指派人员");
        }
        repairOrderService.completeOrder(id, repairResult);
        return Result.success("已完成维修");
    }
}
