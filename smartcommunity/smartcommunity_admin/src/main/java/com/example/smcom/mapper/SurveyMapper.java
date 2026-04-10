package com.example.smcom.mapper;

import com.example.smcom.pojo.Survey;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SurveyMapper {
    int insertSelective(Survey record);
    int updateByPrimaryKeySelective(Survey record);
    int deleteByPrimaryKey(Long id);
    Survey selectByPrimaryKey(Long id);
    List<Survey> selectByStatus(Integer status);
    List<Survey> selectAll();
    List<Survey> selectByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") Integer status);
    int incrementAnswerCount(Long id);
    int countByStatus(@Param("status") Integer status);
    
    // 自动结束过期问卷
    int autoEndExpiredSurveys();
    
    // 统计问卷问题数量
    int countQuestionsBySurveyId(@Param("surveyId") Long surveyId);
}
