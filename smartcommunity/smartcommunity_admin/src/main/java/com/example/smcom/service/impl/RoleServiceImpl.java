package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.RoleMapper;
import com.example.smcom.mapper.WorkerInfoMapper;
import com.example.smcom.pojo.Role;
import com.example.smcom.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 角色服务实现类
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private WorkerInfoMapper workerInfoMapper;

    @Override
    public List<Role> getAll() {
        return roleMapper.selectAll();
    }

    @Override
    public Role getById(Long id) {
        return roleMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Role> getByStatus(Integer status) {
        return roleMapper.selectByStatus(status);
    }

    @Override
    @Transactional
    public void add(Role role) {
        // 检查角色名是否已存在
        Role existRole = roleMapper.selectByRoleName(role.getRoleName());
        if (existRole != null) {
            throw new BusinessException(400, "角色名称已存在");
        }
        role.setStatus(1);  // 默认启用
        role.setCreateTime(new Date());
        roleMapper.insertSelective(role);
    }

    @Override
    @Transactional
    public void update(Role role) {
        Role existRole = roleMapper.selectByPrimaryKey(role.getId());
        if (existRole == null) {
            throw new BusinessException(404, "角色不存在");
        }
        // 检查角色名是否与其他角色重复
        Role duplicateRole = roleMapper.selectByRoleName(role.getRoleName());
        if (duplicateRole != null && !duplicateRole.getId().equals(role.getId())) {
            throw new BusinessException(400, "角色名称已存在");
        }
        roleMapper.updateByPrimaryKeySelective(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Role role = roleMapper.selectByPrimaryKey(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        roleMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Role role = roleMapper.selectByPrimaryKey(id);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        role.setStatus(status);
        roleMapper.updateByPrimaryKeySelective(role);
    }
}
