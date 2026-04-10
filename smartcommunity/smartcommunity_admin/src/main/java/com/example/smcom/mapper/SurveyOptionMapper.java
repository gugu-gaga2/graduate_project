package com.example.smcom.mapper;

import com.example.smcom.pojo.SurveyOption;
import java.util.List;

public interface SurveyOptionMapper {
    int insertSelective(SurveyOption record);
    int updateByPrimaryKeySelective(SurveyOption record);
    int deleteByPrimaryKey(Long id);
    SurveyOption selectByPrimaryKey(Long id);
    List<SurveyOption> selectByQuestionId(Long questionId);
    int deleteByQuestionId(Long questionId);
}
