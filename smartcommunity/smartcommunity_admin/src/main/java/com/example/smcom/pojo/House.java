package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 房屋信息实体类
 */
@Data
public class House {
    private Long id;
    private Long unitId;
    private Long buildingId;
    private Long communityId;
    private String houseNo;
    private Integer floor;
    private Integer roomCount;
    private Integer hallCount;
    private BigDecimal areaSize;
    private String houseType;
    private String orientation;
    private Integer decoration;
    private Integer propertyType;
    private Integer status;
    private BigDecimal rentPrice;
    private BigDecimal salePrice;
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private String description;
    private String images;
    private Date createTime;
    private Date updateTime;
    
    // 关联字段（非数据库字段）
    private String buildingName;
    private String unitName;
    private String communityName;
}
