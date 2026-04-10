package com.example.smcom.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 普通用户表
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
     * 用户邮箱（唯一）
     */
    private String email;

    /**
     * 用户角色（user=普通用户）
     */
    private String role;

    /**
     * 状态（0=禁用，1=启用）
     */
    private Integer status;

    /**
     * 用户家庭住址
     */
    private String address;

    /**
     * 用户缴费情况（如：正常/欠费/已结清）
     */
    private String payStatus;

    /**
     * 用户房屋信息（如：楼栋号、房号）
     */
    private String houseInfo;

    /**
     * 用户房产资料（如：房产证号、产权人）
     */
    private String houseProperty;

    /**
     * 用户头像/照片URL
     */
    private String avatar;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
