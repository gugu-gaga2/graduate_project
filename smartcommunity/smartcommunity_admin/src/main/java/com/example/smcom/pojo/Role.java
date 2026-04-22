package com.example.smcom.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 角色表（物业职位）
 * @TableName role
 */
@Data
public class Role {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 角色名称（如：维修师傅、清洁工、保安、家政阿姨）
     */
    private String roleName;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 权限列表（JSON格式）
     */
    private String permissions;

    /**
     * 可处理的报修类型(逗号分隔，如1,6,7表示水电维修、电工、水暖工)
     */
    private String repairTypes;

    /**
     * 状态（0=禁用，1=启用）
     */
    private Integer status;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
