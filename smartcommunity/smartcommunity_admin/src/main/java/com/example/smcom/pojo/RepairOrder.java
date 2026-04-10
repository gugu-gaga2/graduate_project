package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 报修工单实体类
 */
@Data
public class RepairOrder {
    private Long id;
    private String orderNo;
    private Long customerId;
    private String customerName;
    private String contactPhone;
    private String address;
    private Integer repairType;
    private String repairContent;
    private String images;
    private Integer urgencyLevel;
    private Integer status;
    private Long assigneeId;
    private String assigneeName;
    private Date assignTime;
    private Date completeTime;
    private String repairResult;
    private String feedback;
    private Integer rating;
    private Long adminId;
    private Date createTime;
    private Date updateTime;
}
