package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 房屋租买记录实体类
 */
@Data
public class HouseRental {
    private Long id;
    private String contractNo;
    private Long houseId;
    private String houseNo;
    private Long communityId;
    private String communityName;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Integer dealType;
    private Integer months;
    private Date startDate;
    private Date endDate;
    private BigDecimal dealPrice;
    private Integer paymentMethod;
    private Integer paymentStatus;
    private Integer status;
    private Long adminId;
    private String adminName;
    private String contractFile;
    private String remark;
    private Date createTime;
    private Date updateTime;
    
    // 临时字段
   private Double amount;
    private Integer monthsTemp;
}