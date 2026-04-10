package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 问卷问题实体类
 */
@Data
public class SurveyQuestion {
    private Long id;
    private Long surveyId;
    private String questionText;
    private Integer questionType;
    private Integer isRequired;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
}
