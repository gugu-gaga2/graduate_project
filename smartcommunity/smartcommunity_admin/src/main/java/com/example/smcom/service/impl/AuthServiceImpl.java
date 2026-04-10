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

    private static final String USER_TYPE_ADMIN = "admin";
    private static final String USER_TYPE_CUSTOMER = "user";

    @Autowired
    private AdminService adminService;

    @Autowired
    private CustomerService customerService;

    @Override
    public LoginResponse login(LoginRequest request) {
        String userType = request.getUserType();
        validateUserType(userType);

        if (USER_TYPE_ADMIN.equals(userType)) {
            LoginResponse response = adminService.login(request);
            response.getUser().setUserType(USER_TYPE_ADMIN);
            return response;
        } else if (USER_TYPE_CUSTOMER.equals(userType)) {
            return customerService.login(request);
        }

        throw new BusinessException(400, "无效的用户类型");
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        String userType = request.getUserType();
        validateUserType(userType);

        if (USER_TYPE_ADMIN.equals(userType)) {
            RegisterResponse response = adminService.register(request);
            response.setUserType(USER_TYPE_ADMIN);
            return response;
        } else if (USER_TYPE_CUSTOMER.equals(userType)) {
            return customerService.register(request);
        }

        throw new BusinessException(400, "无效的用户类型");
    }

    /**
     * 校验用户类型
     */
    private void validateUserType(String userType) {
        if (userType == null || userType.isEmpty()) {
            throw new BusinessException(400, "用户类型不能为空");
        }
        if (!USER_TYPE_ADMIN.equals(userType) && !USER_TYPE_CUSTOMER.equals(userType)) {
            throw new BusinessException(400, "无效的用户类型，只能是 admin 或 user");
        }
    }
}
