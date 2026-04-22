package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.WorkerInfo;
import com.example.smcom.service.WorkerInfoService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 物业人员管理控制器
 */
@RestController
@RequestMapping("/api/property/worker")
public class WorkerInfoController {

    @Autowired
    private WorkerInfoService workerInfoService;

    /**
     * 获取物业人员列表
     */
    @GetMapping("/list")
    public Result<PageInfo<WorkerInfo>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        List<WorkerInfo> workers;
        if (keyword != null && !keyword.isEmpty()) {
            workers = workerInfoService.search(keyword);
        } else if (roleId != null) {
            workers = workerInfoService.getByRoleId(roleId);
        } else if (status != null) {
            workers = workerInfoService.getByStatus(status);
        } else {
            workers = workerInfoService.getAll();
        }
        return Result.success(new PageInfo<>(workers));
    }

    /**
     * 获取物业人员详情
     */
    @GetMapping("/{id}")
    public Result<WorkerInfo> getById(@PathVariable Long id) {
        WorkerInfo worker = workerInfoService.getById(id);
        if (worker == null) {
            return Result.error("物业人员不存在");
        }
        return Result.success(worker);
    }

    /**
     * 根据客户ID获取物业人员
     */
    @GetMapping("/customer/{customerId}")
    public Result<WorkerInfo> getByCustomerId(@PathVariable Long customerId) {
        WorkerInfo worker = workerInfoService.getByCustomerId(customerId);
        return Result.success(worker);
    }

    /**
     * 添加物业人员
     */
    @PostMapping
    public Result<String> add(@RequestBody WorkerInfo workerInfo) {
        if (workerInfo.getCustomerId() == null) {
            return Result.error("客户ID不能为空");
        }
        if (workerInfo.getCustomerName() == null || workerInfo.getCustomerName().isEmpty()) {
            return Result.error("姓名不能为空");
        }
        if (workerInfo.getRoleId() == null) {
            return Result.error("请选择职位");
        }
        workerInfoService.add(workerInfo);
        return Result.success("添加成功");
    }

    /**
     * 更新物业人员
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody WorkerInfo workerInfo) {
        workerInfo.setId(id);
        workerInfoService.update(workerInfo);
        return Result.success("更新成功");
    }

    /**
     * 删除物业人员
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        workerInfoService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 更新启用状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        workerInfoService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    /**
     * 更新工作状态（0=空闲，1=工作中）
     */
    @PutMapping("/{id}/work-status")
    public Result<String> updateWorkStatus(@PathVariable Long id, @RequestParam Integer workStatus) {
        workerInfoService.updateWorkStatus(id, workStatus);
        return Result.success("工作状态更新成功");
    }

    /**
     * 获取所有空闲的物业人员（按角色筛选）
     */
    @GetMapping("/available")
    public Result<List<WorkerInfo>> getAvailable(@RequestParam(required = false) Long roleId) {
        List<WorkerInfo> workers;
        if (roleId != null) {
            // 获取该角色下空闲的人员
            List<WorkerInfo> byRole = workerInfoService.getByRoleId(roleId);
            workers = byRole.stream()
                    .filter(w -> w.getWorkStatus() != null && w.getWorkStatus() == 0 &&
                                w.getStatus() != null && w.getStatus() == 1)
                    .toList();
        } else {
            // 获取所有空闲且启用的人员
            workers = workerInfoService.getAll().stream()
                    .filter(w -> w.getWorkStatus() != null && w.getWorkStatus() == 0 &&
                                w.getStatus() != null && w.getStatus() == 1)
                    .toList();
        }
        return Result.success(workers);
    }

    /**
     * 申请成为物业人员（用户端）
     */
    @PostMapping("/apply")
    public Result<String> apply(@RequestBody WorkerInfo workerInfo) {
        if (workerInfo.getCustomerId() == null) {
            return Result.error("客户ID不能为空");
        }
        if (workerInfo.getRoleId() == null) {
            return Result.error("请选择职位");
        }
        workerInfoService.apply(workerInfo);
        return Result.success("申请已提交，请等待审核");
    }

    /**
     * 获取待审核的申请列表（管理员）
     */
    @GetMapping("/pending")
    public Result<List<WorkerInfo>> getPending() {
        List<WorkerInfo> pending = workerInfoService.getByStatus(0);
        return Result.success(pending);
    }

    /**
     * 审核申请（通过/拒绝）
     * @param id 物业人员记录ID
     * @param action 操作类型（approve=通过，reject=拒绝）
     */
    @PutMapping("/review/{id}")
    public Result<String> review(@PathVariable Long id, @RequestParam String action) {
        if ("approve".equals(action)) {
            workerInfoService.review(id, 1);
            return Result.success("审核通过，该用户已成为工作人员");
        } else if ("reject".equals(action)) {
            workerInfoService.review(id, 0);
            return Result.success("已拒绝申请");
        } else {
            return Result.error("无效的操作类型");
        }
    }

}
