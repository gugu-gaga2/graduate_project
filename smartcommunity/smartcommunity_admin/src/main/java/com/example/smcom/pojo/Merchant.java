package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商户信息实体类
 */
@Data
public class Merchant {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;  // 非数据库字段，用于关联查询返回
    private String contactPerson;
    private String contactPhone;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String businessHours;
    private String description;
    private String images;
    private String logo;
    private BigDecimal rating;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    
    // 非数据库字段 - 用于距离计算和显示
    private Double distance;  // 距离（米）
    private String distanceText;  // 距离文本（如"500米"）
}
