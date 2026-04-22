package com.example.smcom.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 物业人员信息表
 * @TableName worker_info
 */
@Data
public class WorkerInfo {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 姓名
     */
    private String customerName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 工作状态（0=空闲，1=工作中）
     */
    private Integer workStatus;

    /**
     * 工作经验
     */
    private String workExperience;

    /**
     * 技能标签
     */
    private String skills;

    /**
     * 接单数量
     */
    private Integer orderCount;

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
