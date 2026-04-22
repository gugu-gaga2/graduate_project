package com.example.smcom.service.impl;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.service.AdminService;
import com.example.smcom.service.AuthService;
import com.example.smcom.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 统一认证服务实现类 - 根据用户类型分发到不同的服务
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String USER_TYPE_ADMIN = "admin";  // 管理员
    private static final String USER_TYPE_CUSTOMER = "customer";  // 普通用户

    @Autowired
    private AdminService adminService;

    @Autowired
    private CustomerService customerService;

    @Override
    public LoginResponse login(LoginRequest request) {
        String userType = request.getUserType();
        
        // 判断是管理员还是普通用户
        if ("admin".equalsIgnoreCase(userType)) {
            return adminService.login(request);
        } else {
            // 其他情况都当作普通用户处理
            return customerService.login(request);
        }
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        String userType = request.getUserType();
        
        if ("admin".equalsIgnoreCase(userType)) {
            return adminService.register(request);
        } else {
            return customerService.register(request);
        }
    }
}
