package com.example.smcom.mapper;

import com.example.smcom.pojo.SurveyAnswerDetail;
import java.util.List;

public interface SurveyAnswerDetailMapper {
    int insertSelective(SurveyAnswerDetail record);
    SurveyAnswerDetail selectByPrimaryKey(Long id);
    List<SurveyAnswerDetail> selectByAnswerId(Long answerId);
    List<SurveyAnswerDetail> selectByQuestionId(Long questionId);
}
