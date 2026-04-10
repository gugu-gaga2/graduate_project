package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 问卷答案明细实体类
 */
@Data
public class SurveyAnswerDetail {
    private Long id;
    private Long answerId;
    private Long questionId;
    private Long optionId;
    private String answerText;
    private Integer score;
    private Date createTime;
}
