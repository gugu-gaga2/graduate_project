package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.dto.LoginRequest;
import com.example.smcom.dto.LoginResponse;
import com.example.smcom.dto.RegisterRequest;
import com.example.smcom.dto.RegisterResponse;
import com.example.smcom.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 统一认证控制器 - 登录/注册
 * 支持管理员和普通用户两种角色
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 统一登录接口
     * @param request 登录请求（userName, password, userType）
     * @return 登录响应（token + 用户信息）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Validated LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success("登录成功", response);
    }

    /**
     * 统一注册接口
     * @param request 注册请求（userName, password, realName, phone, email, userType）
     * @return 注册响应（用户信息）
     */
    @PostMapping("/register")
    public Result<RegisterResponse> register(@RequestBody @Validated RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return Result.success("注册成功", response);
    }
}
