package com.example.smcom.pojo;

import java.util.Date;
import lombok.Data;

/**
 * 管理员表
 * @TableName admin
 */
@Data
public class Admin {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 管理员账号（唯一）
     */
    private String userName;

    /**
     * 密码（BCrypt加密存储）
     */
    private String password;

    /**
     * 管理员真实姓名
     */
    private String realName;

    /**
     * 管理员手机号（唯一）
     */
    private String phone;

    /**
     * 管理员邮箱（唯一）
     */
    private String email;

    /**
     * 角色（super_admin=超级管理员/admin=普通管理员）
     */
    private String role;

    /**
     * 状态（0=禁用，1=启用）
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}