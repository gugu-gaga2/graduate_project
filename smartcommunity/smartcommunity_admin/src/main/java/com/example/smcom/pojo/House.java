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
    private Long buildingId;
    private Long communityId;
    private String houseNo;      // 房号，如 "101"、"2801"
    private Integer floor;       // 楼层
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
    private String communityName;

    // 筛选字段（非数据库字段）
    private BigDecimal minArea;  // 最小面积
    private BigDecimal maxArea;  // 最大面积
}
