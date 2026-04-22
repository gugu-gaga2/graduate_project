package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 楼栋信息实体类
 */
@Data
public class Building {
    private Long id;
    private Long communityId;
    private String buildingNo;
    private String buildingName;
    private Integer buildingType;
    private Integer totalFloors;
    private Integer totalUnits;
    private Integer householdsPerFloor;  // 每层户数
    private Integer totalHouseholds;     // 总户数（自动计算）
    private Integer buildYear;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    
    // 关联字段（非数据库字段）
    private String communityName;
}
