package com.example.smcom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 注册响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private Long id;
    private String userName;
    private String realName;
    private String phone;
    private String email;
    private String role;
    /**
     * 用户类型：admin-管理员，customer-普通用户
     */
    private String userType;
}