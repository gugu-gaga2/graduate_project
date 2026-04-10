package com.example.smcom.service;

import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;

/**
 * 统一认证服务接口 - 根据用户类型分发到不同的服务
 */
public interface AuthService {

    /**
     * 统一登录入口
     * @param request 登录请求（包含userType）
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request);

    /**
     * 统一注册入口
     * @param request 注册请求（包含userType）
     * @return 注册响应
     */
    RegisterResponse register(RegisterRequest request);
}
