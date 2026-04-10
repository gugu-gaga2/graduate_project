package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 公告阅读记录实体类
 */
@Data
public class NoticeRead {
    private Long id;
    private Long noticeId;
    private Long customerId;
    private Date readTime;
}
