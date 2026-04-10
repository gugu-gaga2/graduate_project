package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 单元信息实体类
 */
@Data
public class Unit {
    private Long id;
    private Long buildingId;
    private String unitNo;
    private String unitName;
    private Integer totalFloors;
    private Integer householdsPerFloor;
    private Integer totalHouseholds;
    private Integer hasElevator;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    
    // 关联字段（非数据库字段）
    private String buildingName;
    private String communityName;
}
