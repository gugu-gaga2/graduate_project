package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车位租买记录实体类
 */
@Data
public class ParkingRental {
    private Long id;
    private String contractNo;
    private Long spaceId;
    private String spaceNo;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Integer dealType;
    private Integer months;  // 租赁月数
    private Date startDate;
    private Date endDate;
    private BigDecimal dealPrice;
    private Double amount;  // 前端传入的金额
    private Integer paymentMethod;
    private Integer paymentStatus;
    private Integer status;
    private Long adminId;
    private String adminName;
    private String contractFile;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
