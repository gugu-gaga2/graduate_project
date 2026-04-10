package com.example.smcom.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 社区信息实体类
 */
@Data
public class Community {
    private Long id;
    private String name;
    private String code;
    private String address;
    private BigDecimal totalArea;
    private Integer totalBuildings;
    private Integer totalUnits;
    private Integer totalHouseholds;
    private String developer;
    private String propertyCompany;
    private String contactPhone;
    private String description;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
