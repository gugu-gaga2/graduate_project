package com.example.smcom.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String userName;

    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 用户类型：admin-管理员，customer-普通用户
     */
    @NotNull(message = "用户类型不能为空")
    private String userType;
}
