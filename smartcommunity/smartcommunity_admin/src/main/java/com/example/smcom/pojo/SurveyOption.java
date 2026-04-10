package com.example.smcom.pojo;

import lombok.Data;
import java.util.Date;

/**
 * 问卷选项实体类
 */
@Data
public class SurveyOption {
    private Long id;
    private Long questionId;
    private String optionText;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
}
