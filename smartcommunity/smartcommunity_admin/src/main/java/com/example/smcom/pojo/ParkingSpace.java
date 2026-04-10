package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车位信息实体类
 */
@Data
public class ParkingSpace {
    private Long id;
    private String spaceNo;
    private String areaCode;
    private String areaName;
    private Integer floor;
    private Integer spaceType;
    private Integer status;
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private BigDecimal price;
    private BigDecimal rentPrice;
    private BigDecimal areaSize;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
