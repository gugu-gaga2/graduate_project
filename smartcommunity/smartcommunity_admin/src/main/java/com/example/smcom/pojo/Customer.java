package com.example.smcom.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 用户信息表
 * @TableName customer
 */
@Data
public class Customer {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户名（登录账号，唯一）
     */
    private String userName;

    /**
     * 密码（BCrypt加密存储）
     */
    private String password;

    /**
     * 用户真实姓名
     */
    private String realName;

    /**
     * 性别（0=未知，1=男，2=女）
     */
    private Integer gender;

    /**
     * 用户年龄
     */
    private Integer age;

    /**
     * 用户手机号（唯一）
     */
    private String phone;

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

    /**
     * 用户类型（0=游客，1=居民，2=工作人员）
     */
    private Integer userType;
}
