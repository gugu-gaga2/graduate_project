package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 居民档案实体类
 */
@Data
public class Resident {
    private Long id;
    private Long communityId;
    private Long houseId;
    private String name;
    private Integer gender;
    private Date birthDate;
    private String idCard;
    private String phone;
    private Integer residentType;
    private String relationToOwner;
    private Date moveInDate;
    private Date moveOutDate;
    private Integer isOwner;
    private String emergencyContact;
    private String emergencyPhone;
    private String remark;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
