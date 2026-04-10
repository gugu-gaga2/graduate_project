package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 通知公告实体类
 */
@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private Integer noticeType;
    private Date publishTime;
    private Date expireTime;
    private Integer isTop;
    private Integer targetType;
    private String targetIds;
    private Integer readCount;
    private String coverImage;
    private String attachments;
    private Integer status;
    private Long adminId;
    private String adminName;
    private Date createTime;
    private Date updateTime;
}
