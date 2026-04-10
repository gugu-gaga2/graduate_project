package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 服务分类实体类
 */
@Data
public class ServiceCategory {
    private Long id;
    private String name;
    private String code;
    private String icon;
    private Integer sortOrder;
    private String description;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
