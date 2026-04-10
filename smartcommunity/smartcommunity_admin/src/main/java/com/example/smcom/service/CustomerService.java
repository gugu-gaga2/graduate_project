package com.example.smcom.service;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.pojo.Customer;

import java.util.List;

/**
 * 普通用户服务接口
 */
public interface CustomerService {
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     */
    RegisterResponse register(RegisterRequest request);

    /**
     * 根据用户名查询用户
     */
    Customer getByUserName(String userName);

    /**
     * 根据ID查询用户
     */
    Customer getById(Long id);

    /**
     * 获取所有用户
     */
    List<Customer> getAll();

    /**
     * 根据关键字搜索用户
     */
    List<Customer> selectByKeyword(String keyword);

    /**
     * 更新用户
     */
    void update(Customer customer);

    /**
     * 根据ID删除用户
     */
    void deleteById(Long id);

    /**
     * 修改密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);
}
