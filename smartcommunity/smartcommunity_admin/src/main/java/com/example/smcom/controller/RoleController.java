package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.pojo.Role;
import com.example.smcom.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器（物业职位管理）
 */
@RestController
@RequestMapping("/api/property/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 获取所有角色
     */
    @GetMapping("/list")
    public Result<List<Role>> list() {
        return Result.success(roleService.getAll());
    }

    /**
     * 获取所有启用的角色（下拉框用）
     */
    @GetMapping("/options")
    public Result<List<Role>> options() {
        return Result.success(roleService.getByStatus(1));
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    /**
     * 添加角色
     */
    @PostMapping
    public Result<String> add(@RequestBody Role role) {
        if (role.getRoleName() == null || role.getRoleName().isEmpty()) {
            return Result.error("角色名称不能为空");
        }
        roleService.add(role);
        return Result.success("添加成功");
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        roleService.update(role);
        return Result.success("更新成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 更新角色状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        roleService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
}
