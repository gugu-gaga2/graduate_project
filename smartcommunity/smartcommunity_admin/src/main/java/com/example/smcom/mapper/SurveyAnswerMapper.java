package com.example.smcom.mapper;

import com.example.smcom.pojo.SurveyAnswer;
import java.util.List;

public interface SurveyAnswerMapper {
    int insertSelective(SurveyAnswer record);
    SurveyAnswer selectByPrimaryKey(Long id);
    List<SurveyAnswer> selectBySurveyId(Long surveyId);
    List<SurveyAnswer> selectByCustomerId(Long customerId);
    int countBySurveyId(Long surveyId);
}
