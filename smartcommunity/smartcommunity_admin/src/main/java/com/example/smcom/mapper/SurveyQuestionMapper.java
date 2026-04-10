package com.example.smcom.mapper;

import com.example.smcom.pojo.SurveyQuestion;
import java.util.List;

public interface SurveyQuestionMapper {
    int insertSelective(SurveyQuestion record);
    int updateByPrimaryKeySelective(SurveyQuestion record);
    int deleteByPrimaryKey(Long id);
    SurveyQuestion selectByPrimaryKey(Long id);
    List<SurveyQuestion> selectBySurveyId(Long surveyId);
    int deleteBySurveyId(Long surveyId);
}
