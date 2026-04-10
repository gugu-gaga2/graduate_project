package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 问卷答卷实体类
 */
@Data
public class SurveyAnswer {
    private Long id;
    private Long surveyId;
    private Long customerId;
    private String customerName;
    private Date answerTime;
    private String ipAddress;
    private Date createTime;
}
