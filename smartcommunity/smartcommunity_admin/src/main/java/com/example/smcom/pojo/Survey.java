package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 问卷实体类
 */
@Data
public class Survey {
    private Long id;
    private String title;
    private String description;
    private Integer surveyType;
    private Date startTime;
    private Date endTime;
    private Integer isAnonymous;
    private Integer maxAnswers;
    private Integer currentAnswers;
    private Integer status;
    private Long adminId;
    private String adminName;
    private Date createTime;
    private Date updateTime;

    // 用于接收前端传递的题目数据（非数据库字段）
    private List<Map<String, Object>> questions;
    
    // 问题数量（非数据库字段，用于展示）
    private Integer questionCount;
}
