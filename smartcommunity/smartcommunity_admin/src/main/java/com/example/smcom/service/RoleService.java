package com.example.smcom.service;

import com.example.smcom.pojo.Role;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {
    /**
     * 获取所有角色
     */
    List<Role> getAll();

    /**
     * 根据ID获取角色
     */
    Role getById(Long id);

    /**
     * 根据状态获取角色
     */
    List<Role> getByStatus(Integer status);

    /**
     * 添加角色
     */
    void add(Role role);

    /**
     * 更新角色
     */
    void update(Role role);

    /**
     * 删除角色
     */
    void delete(Long id);

    /**
     * 更新角色状态
     */
    void updateStatus(Long id, Integer status);
}
