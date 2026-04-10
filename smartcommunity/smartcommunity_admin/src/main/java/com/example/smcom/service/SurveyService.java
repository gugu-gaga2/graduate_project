package com.example.smcom.service;

import com.example.smcom.pojo.Survey;
import java.util.List;
import java.util.Map;

public interface SurveyService {
    Survey create(Survey survey);
    Survey getById(Long id);
    List<Survey> getByStatus(Integer status);
    List<Survey> getByKeywordAndStatus(String keyword, Integer status);
    List<Survey> getAll();
    void update(Survey survey);
    void publish(Long id);
    void end(Long id);
    void delete(Long id);
    void incrementAnswerCount(Long id);
    int countByStatus(Integer status);
    
    // 自动结束过期问卷
    void autoEndExpiredSurveys();

    // 用户端功能
    List<Map<String, Object>> getQuestionsWithOptions(Long surveyId);
    void submitAnswer(Long surveyId, Long customerId, String customerName, List<Object> answers);
    List<Map<String, Object>> getSubmissionsByCustomerId(Long customerId);
    
    // 满意度调查提交
    void submitSatisfaction(Long surveyId, Long customerId, String customerName, 
                           Integer satisfactionLevel, String comment, List<Object> answers);
    
    // 意见征集提交
    void submitOpinion(Long surveyId, Long customerId, String customerName, 
                      Boolean isAgree, String comment, List<Object> answers);
    
    // 统计功能
    Map<String, Object> getSurveyStatistics(Long surveyId);
}
