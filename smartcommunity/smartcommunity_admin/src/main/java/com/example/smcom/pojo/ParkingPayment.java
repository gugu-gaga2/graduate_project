package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车位付款记录实体类
 */
@Data
public class ParkingPayment {
    private Long id;
    private Long rentalId;
    private String paymentNo;
    private BigDecimal paymentAmount;
    private Integer paymentType;
    private Date paymentTime;
    private Integer paymentMethod;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
