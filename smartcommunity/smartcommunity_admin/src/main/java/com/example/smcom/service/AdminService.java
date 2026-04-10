package com.example.smcom.service;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.pojo.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService {
    /**
     * 管理员登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 管理员注册
     */
    RegisterResponse register(RegisterRequest request);

    /**
     * 根据用户名查询管理员
     */
    Admin getByUserName(String userName);

    /**
     * 根据ID查询管理员
     */
    Admin getById(Long id);

    /**
     * 更新管理员信息
     */
    void update(Admin admin);

    /**
     * 修改密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);
}
