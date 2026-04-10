package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.SurveyAnswerDetailMapper;
import com.example.smcom.mapper.SurveyAnswerMapper;
import com.example.smcom.mapper.SurveyMapper;
import com.example.smcom.mapper.SurveyOptionMapper;
import com.example.smcom.mapper.SurveyQuestionMapper;
import com.example.smcom.pojo.Survey;
import com.example.smcom.pojo.SurveyAnswer;
import com.example.smcom.pojo.SurveyAnswerDetail;
import com.example.smcom.pojo.SurveyOption;
import com.example.smcom.pojo.SurveyQuestion;
import com.example.smcom.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SurveyServiceImpl implements SurveyService {

    @Autowired
    private SurveyMapper surveyMapper;

    @Autowired
    private SurveyQuestionMapper surveyQuestionMapper;

    @Autowired
    private SurveyOptionMapper surveyOptionMapper;

    @Autowired
    private SurveyAnswerMapper surveyAnswerMapper;

    @Autowired
    private SurveyAnswerDetailMapper surveyAnswerDetailMapper;

    @Override
    @Transactional
    public Survey create(Survey survey) {
        survey.setStatus(0);
        survey.setCurrentAnswers(0);
        surveyMapper.insertSelective(survey);

        // 保存题目和选项
        if (survey.getQuestions() != null && !survey.getQuestions().isEmpty()) {
            int sortOrder = 1;
            for (Map<String, Object> q : survey.getQuestions()) {
                SurveyQuestion question = new SurveyQuestion();
                question.setSurveyId(survey.getId());
                question.setQuestionText((String) q.get("questionText"));
                question.setQuestionType(((Number) q.get("questionType")).intValue());
                question.setIsRequired(1);
                question.setSortOrder(sortOrder++);
                surveyQuestionMapper.insertSelective(question);

                // 保存选项（单选/多选题）
                if (question.getQuestionType() == 1 || question.getQuestionType() == 2) {
                    @SuppressWarnings("unchecked")
                    List<String> options = (List<String>) q.get("options");
                    if (options != null) {
                        int optOrder = 1;
                        for (String optText : options) {
                            SurveyOption option = new SurveyOption();
                            option.setQuestionId(question.getId());
                            option.setOptionText(optText);
                            option.setSortOrder(optOrder++);
                            surveyOptionMapper.insertSelective(option);
                        }
                    }
                }
            }
        }

        return survey;
    }

    @Override
    public Survey getById(Long id) {
        return surveyMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Survey> getByStatus(Integer status) {
        // 先自动结束过期问卷
        autoEndExpiredSurveys();
        List<Survey> surveys = surveyMapper.selectByStatus(status);
        fillQuestionCount(surveys);
        return surveys;
    }

    @Override
    public List<Survey> getByKeywordAndStatus(String keyword, Integer status) {
        // 先自动结束过期问卷
        autoEndExpiredSurveys();
        List<Survey> surveys = surveyMapper.selectByKeywordAndStatus(keyword, status);
        fillQuestionCount(surveys);
        return surveys;
    }

    @Override
    public List<Survey> getAll() {
        // 先自动结束过期问卷
        autoEndExpiredSurveys();
        List<Survey> surveys = surveyMapper.selectAll();
        fillQuestionCount(surveys);
        return surveys;
    }

    @Override
    @Transactional
    public void update(Survey survey) {
        surveyMapper.updateByPrimaryKeySelective(survey);

        // 如果有题目数据，先删除旧题目再重新添加
        if (survey.getQuestions() != null) {
            // 删除旧题目和选项
            List<SurveyQuestion> oldQuestions = surveyQuestionMapper.selectBySurveyId(survey.getId());
            for (SurveyQuestion oldQ : oldQuestions) {
                surveyOptionMapper.deleteByQuestionId(oldQ.getId());
            }
            surveyQuestionMapper.deleteBySurveyId(survey.getId());

            // 重新添加题目和选项
            int sortOrder = 1;
            for (Map<String, Object> q : survey.getQuestions()) {
                SurveyQuestion question = new SurveyQuestion();
                question.setSurveyId(survey.getId());
                question.setQuestionText((String) q.get("questionText"));
                question.setQuestionType(((Number) q.get("questionType")).intValue());
                question.setIsRequired(1);
                question.setSortOrder(sortOrder++);
                surveyQuestionMapper.insertSelective(question);

                // 保存选项（单选/多选题）
                if (question.getQuestionType() == 1 || question.getQuestionType() == 2) {
                    @SuppressWarnings("unchecked")
                    List<String> options = (List<String>) q.get("options");
                    if (options != null) {
                        int optOrder = 1;
                        for (String optText : options) {
                            SurveyOption option = new SurveyOption();
                            option.setQuestionId(question.getId());
                            option.setOptionText(optText);
                            option.setSortOrder(optOrder++);
                            surveyOptionMapper.insertSelective(option);
                        }
                    }
                }
            }
        }
    }

    @Override
    @Transactional
    public void publish(Long id) {
        Survey survey = getById(id);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        survey.setStatus(1);
        surveyMapper.updateByPrimaryKeySelective(survey);
    }

    @Override
    @Transactional
    public void end(Long id) {
        Survey survey = getById(id);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        survey.setStatus(2);
        surveyMapper.updateByPrimaryKeySelective(survey);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 删除关联的题目和选项
        List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(id);
        for (SurveyQuestion q : questions) {
            surveyOptionMapper.deleteByQuestionId(q.getId());
        }
        surveyQuestionMapper.deleteBySurveyId(id);
        surveyMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void incrementAnswerCount(Long id) {
        surveyMapper.incrementAnswerCount(id);
    }

    @Override
    public int countByStatus(Integer status) {
        return surveyMapper.countByStatus(status);
    }
    
    @Override
    @Transactional
    public void autoEndExpiredSurveys() {
        surveyMapper.autoEndExpiredSurveys();
    }
    
    /**
     * 为问卷列表填充问题数量
     */
    private void fillQuestionCount(List<Survey> surveys) {
        for (Survey survey : surveys) {
            int count = surveyMapper.countQuestionsBySurveyId(survey.getId());
            survey.setQuestionCount(count);
        }
    }

    // ==================== 用户端功能实现 ====================

    @Override
    public List<Map<String, Object>> getQuestionsWithOptions(Long surveyId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }

        List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(surveyId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (SurveyQuestion q : questions) {
            Map<String, Object> questionMap = new HashMap<>();
            questionMap.put("id", q.getId());
            questionMap.put("questionText", q.getQuestionText());
            questionMap.put("questionType", q.getQuestionType());
            questionMap.put("isRequired", q.getIsRequired());

            // 获取选项（单选/多选题）
            if (q.getQuestionType() != null && (q.getQuestionType() == 1 || q.getQuestionType() == 2)) {
                List<SurveyOption> options = surveyOptionMapper.selectByQuestionId(q.getId());
                List<String> optionTexts = new ArrayList<>();
                for (SurveyOption opt : options) {
                    optionTexts.add(opt.getOptionText());
                }
                questionMap.put("options", optionTexts);
            }

            result.add(questionMap);
        }

        return result;
    }

    @Override
    @Transactional
    public void submitAnswer(Long surveyId, Long customerId, String customerName, List<Object> answers) {
        // 先检查并结束过期问卷
        autoEndExpiredSurveys();
        
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        if (!Integer.valueOf(1).equals(survey.getStatus())) {
            throw new BusinessException(400, "问卷未开放或已结束");
        }

        // 检查用户是否已参与
        if (customerId != null) {
            List<SurveyAnswer> existing = surveyAnswerMapper.selectByCustomerId(customerId);
            for (SurveyAnswer ea : existing) {
                if (ea.getSurveyId() != null && ea.getSurveyId().equals(surveyId)) {
                    throw new BusinessException(400, "您已参与过该问卷");
                }
            }
        }

        // 创建答卷记录
        SurveyAnswer answer = new SurveyAnswer();
        answer.setSurveyId(surveyId);
        answer.setCustomerId(customerId);
        answer.setCustomerName(customerName);
        surveyAnswerMapper.insertSelective(answer);

        // 获取问卷题目
        List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(surveyId);

        // 保存答案明细
        for (int i = 0; i < answers.size() && i < questions.size(); i++) {
            SurveyQuestion question = questions.get(i);
            Object userAnswer = answers.get(i);

            SurveyAnswerDetail detail = new SurveyAnswerDetail();
            detail.setAnswerId(answer.getId());
            detail.setQuestionId(question.getId());

            Integer questionType = question.getQuestionType();
            if (questionType != null && questionType == 3) {
                // 简答题 - 直接保存文本
                detail.setAnswerText(userAnswer != null ? userAnswer.toString() : "");
            } else if (questionType != null && (questionType == 1 || questionType == 2)) {
                // 单选/多选 - 保存选项索引对应的文本
                List<SurveyOption> options = surveyOptionMapper.selectByQuestionId(question.getId());
                if (questionType == 1 && userAnswer instanceof Integer) {
                    // 单选
                    int idx = (Integer) userAnswer;
                    if (idx >= 0 && idx < options.size()) {
                        detail.setOptionId(options.get(idx).getId());
                        detail.setAnswerText(options.get(idx).getOptionText());
                    }
                } else if (questionType == 2 && userAnswer instanceof List) {
                    // 多选
                    @SuppressWarnings("unchecked")
                    List<Integer> indices = (List<Integer>) userAnswer;
                    StringBuilder sb = new StringBuilder();
                    for (int idx : indices) {
                        if (idx >= 0 && idx < options.size()) {
                            if (sb.length() > 0) sb.append(",");
                            sb.append(options.get(idx).getOptionText());
                        }
                    }
                    detail.setAnswerText(sb.toString());
                }
            }

            surveyAnswerDetailMapper.insertSelective(detail);
        }

        // 更新参与人数
        surveyMapper.incrementAnswerCount(surveyId);
    }

    @Override
    public List<Map<String, Object>> getSubmissionsByCustomerId(Long customerId) {
        List<SurveyAnswer> answers = surveyAnswerMapper.selectByCustomerId(customerId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (SurveyAnswer answer : answers) {
            Survey survey = surveyMapper.selectByPrimaryKey(answer.getSurveyId());
            if (survey != null) {
                Map<String, Object> submission = new HashMap<>();
                submission.put("id", answer.getId());
                submission.put("surveyId", survey.getId());
                submission.put("title", survey.getTitle());
                submission.put("surveyType", survey.getSurveyType());
                submission.put("submitTime", answer.getAnswerTime());
                result.add(submission);
            }
        }

        return result;
    }
    
    @Override
    @Transactional
    public void submitSatisfaction(Long surveyId, Long customerId, String customerName,
                                  Integer satisfactionLevel, String comment, List<Object> answers) {
        // 先检查并结束过期问卷
        autoEndExpiredSurveys();
        
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        if (!Integer.valueOf(1).equals(survey.getStatus())) {
            throw new BusinessException(400, "问卷未开放或已结束");
        }
        if (!Integer.valueOf(1).equals(survey.getSurveyType())) {
            throw new BusinessException(400, "该问卷不是满意度调查");
        }
        
        // 检查用户是否已参与
        checkUserAlreadySubmitted(surveyId, customerId);

        // 创建答卷记录
        SurveyAnswer answer = new SurveyAnswer();
        answer.setSurveyId(surveyId);
        answer.setCustomerId(customerId);
        answer.setCustomerName(customerName);
        surveyAnswerMapper.insertSelective(answer);

        // 保存满意度答案
        String[] levels = {"非常不满意", "不满意", "一般", "满意", "非常满意"};
        String levelText = satisfactionLevel >= 1 && satisfactionLevel <= 5 
                          ? levels[satisfactionLevel - 1] : "未知";
        
        SurveyAnswerDetail detail = new SurveyAnswerDetail();
        detail.setAnswerId(answer.getId());
        detail.setAnswerText("满意程度：" + levelText + "（" + satisfactionLevel + "分）");
        if (comment != null && !comment.trim().isEmpty()) {
            detail.setAnswerText(detail.getAnswerText() + "；意见：" + comment);
        }
        surveyAnswerDetailMapper.insertSelective(detail);

        // 保存题目答案（如果有）
        saveQuestionAnswers(answer.getId(), surveyId, answers);

        // 更新参与人数
        surveyMapper.incrementAnswerCount(surveyId);
    }
    
    @Override
    @Transactional
    public void submitOpinion(Long surveyId, Long customerId, String customerName,
                             Boolean isAgree, String comment, List<Object> answers) {
        // 先检查并结束过期问卷
        autoEndExpiredSurveys();
        
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        if (!Integer.valueOf(1).equals(survey.getStatus())) {
            throw new BusinessException(400, "问卷未开放或已结束");
        }
        if (!Integer.valueOf(2).equals(survey.getSurveyType())) {
            throw new BusinessException(400, "该问卷不是意见征集");
        }
        
        // 检查用户是否已参与
        checkUserAlreadySubmitted(surveyId, customerId);

        // 创建答卷记录
        SurveyAnswer answer = new SurveyAnswer();
        answer.setSurveyId(surveyId);
        answer.setCustomerId(customerId);
        answer.setCustomerName(customerName);
        surveyAnswerMapper.insertSelective(answer);

        // 保存意见征集答案
        String agreeText = isAgree ? "同意" : "不同意";
        SurveyAnswerDetail detail = new SurveyAnswerDetail();
        detail.setAnswerId(answer.getId());
        detail.setAnswerText("意见：" + agreeText);
        if (comment != null && !comment.trim().isEmpty()) {
            detail.setAnswerText(detail.getAnswerText() + "；补充意见：" + comment);
        }
        surveyAnswerDetailMapper.insertSelective(detail);

        // 保存题目答案（如果有）
        saveQuestionAnswers(answer.getId(), surveyId, answers);

        // 更新参与人数
        surveyMapper.incrementAnswerCount(surveyId);
    }
    
    /**
     * 保存问卷题目答案
     */
    private void saveQuestionAnswers(Long answerId, Long surveyId, List<Object> answers) {
        if (answers == null || answers.isEmpty()) {
            return;
        }
        
        List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(surveyId);
        
        for (int i = 0; i < answers.size() && i < questions.size(); i++) {
            SurveyQuestion question = questions.get(i);
            Object userAnswer = answers.get(i);
            
            // 跳过空答案
            if (userAnswer == null) continue;
            if (userAnswer instanceof List && ((List<?>) userAnswer).isEmpty()) continue;
            if (userAnswer instanceof String && ((String) userAnswer).trim().isEmpty()) continue;
            
            SurveyAnswerDetail detail = new SurveyAnswerDetail();
            detail.setAnswerId(answerId);
            detail.setQuestionId(question.getId());

            Integer questionType = question.getQuestionType();
            if (questionType != null && questionType == 3) {
                // 简答题
                detail.setAnswerText(userAnswer.toString());
            } else if (questionType != null && (questionType == 1 || questionType == 2)) {
                // 单选/多选
                List<SurveyOption> options = surveyOptionMapper.selectByQuestionId(question.getId());
                if (questionType == 1 && userAnswer instanceof Integer) {
                    int idx = (Integer) userAnswer;
                    if (idx >= 0 && idx < options.size()) {
                        detail.setOptionId(options.get(idx).getId());
                        detail.setAnswerText(options.get(idx).getOptionText());
                    }
                } else if (questionType == 2 && userAnswer instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Integer> indices = (List<Integer>) userAnswer;
                    StringBuilder sb = new StringBuilder();
                    for (int idx : indices) {
                        if (idx >= 0 && idx < options.size()) {
                            if (sb.length() > 0) sb.append(",");
                            sb.append(options.get(idx).getOptionText());
                        }
                    }
                    detail.setAnswerText(sb.toString());
                }
            }

            surveyAnswerDetailMapper.insertSelective(detail);
        }
    }
    
    /**
     * 检查用户是否已参与过问卷
     */
    private void checkUserAlreadySubmitted(Long surveyId, Long customerId) {
        if (customerId != null) {
            List<SurveyAnswer> existing = surveyAnswerMapper.selectByCustomerId(customerId);
            for (SurveyAnswer ea : existing) {
                if (ea.getSurveyId() != null && ea.getSurveyId().equals(surveyId)) {
                    throw new BusinessException(400, "您已参与过该问卷");
                }
            }
        }
    }
    
    @Override
    public Map<String, Object> getSurveyStatistics(Long surveyId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException(404, "问卷不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("survey", survey);
        result.put("totalParticipants", survey.getCurrentAnswers());
        
        // 获取所有答案
        List<SurveyAnswer> answers = surveyAnswerMapper.selectBySurveyId(surveyId);
        
        if (Integer.valueOf(1).equals(survey.getSurveyType())) {
            // 满意度调查统计
            Map<Integer, Integer> satisfactionCount = new HashMap<>();
            for (int i = 1; i <= 5; i++) satisfactionCount.put(i, 0);
            
            // 获取第一道题目的选项（通常满意度调查第一题是总体满意度）
            List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(surveyId);
            if (!questions.isEmpty()) {
                SurveyQuestion firstQuestion = questions.get(0);
                if (firstQuestion.getQuestionType() != null && 
                    (firstQuestion.getQuestionType() == 1 || firstQuestion.getQuestionType() == 2)) {
                    // 从第一道题的答案统计满意度
                    List<SurveyOption> options = surveyOptionMapper.selectByQuestionId(firstQuestion.getId());
                    
                    for (SurveyAnswer answer : answers) {
                        List<SurveyAnswerDetail> details = surveyAnswerDetailMapper.selectByAnswerId(answer.getId());
                        for (SurveyAnswerDetail detail : details) {
                            if (firstQuestion.getId().equals(detail.getQuestionId())) {
                                String text = detail.getAnswerText();
                                if (text != null) {
                                    // 根据选项文本匹配满意程度
                                    if (text.contains("非常满意")) satisfactionCount.merge(5, 1, Integer::sum);
                                    else if (text.contains("满意") && !text.contains("非常满意") && !text.contains("不满意")) satisfactionCount.merge(4, 1, Integer::sum);
                                    else if (text.contains("一般")) satisfactionCount.merge(3, 1, Integer::sum);
                                    else if (text.contains("不满意") && !text.contains("非常不满意")) satisfactionCount.merge(2, 1, Integer::sum);
                                    else if (text.contains("非常不满意")) satisfactionCount.merge(1, 1, Integer::sum);
                                }
                            }
                        }
                    }
                }
            }
            
            // 兼容旧格式：检查是否有"满意程度："格式的答案
            for (SurveyAnswer answer : answers) {
                List<SurveyAnswerDetail> details = surveyAnswerDetailMapper.selectByAnswerId(answer.getId());
                for (SurveyAnswerDetail detail : details) {
                    String text = detail.getAnswerText();
                    if (text != null && text.contains("满意程度：") && detail.getQuestionId() == null) {
                        if (text.contains("非常满意")) satisfactionCount.merge(5, 1, Integer::sum);
                        else if (text.contains("满意") && !text.contains("非常满意") && !text.contains("不满意")) satisfactionCount.merge(4, 1, Integer::sum);
                        else if (text.contains("一般")) satisfactionCount.merge(3, 1, Integer::sum);
                        else if (text.contains("不满意") && !text.contains("非常不满意")) satisfactionCount.merge(2, 1, Integer::sum);
                        else if (text.contains("非常不满意")) satisfactionCount.merge(1, 1, Integer::sum);
                    }
                }
            }
            
            result.put("satisfactionCount", satisfactionCount);
            
            // 计算平均分
            double avgScore = 0;
            int totalVotes = 0;
            for (Map.Entry<Integer, Integer> entry : satisfactionCount.entrySet()) {
                avgScore += entry.getKey() * entry.getValue();
                totalVotes += entry.getValue();
            }
            result.put("averageScore", totalVotes > 0 ? Math.round(avgScore / totalVotes * 10) / 10.0 : 0);
            
        } else if (Integer.valueOf(2).equals(survey.getSurveyType())) {
            // 意见征集统计
            int agreeCount = 0;
            int disagreeCount = 0;
            
            // 获取第一道题目（通常是是否同意的问题）
            List<SurveyQuestion> questions = surveyQuestionMapper.selectBySurveyId(surveyId);
            if (!questions.isEmpty()) {
                SurveyQuestion firstQuestion = questions.get(0);
                if (firstQuestion.getQuestionType() != null && 
                    (firstQuestion.getQuestionType() == 1 || firstQuestion.getQuestionType() == 2)) {
                    // 从第一道题的答案统计同意/不同意
                    for (SurveyAnswer answer : answers) {
                        List<SurveyAnswerDetail> details = surveyAnswerDetailMapper.selectByAnswerId(answer.getId());
                        for (SurveyAnswerDetail detail : details) {
                            if (firstQuestion.getId().equals(detail.getQuestionId())) {
                                String text = detail.getAnswerText();
                                if (text != null) {
                                    if (text.contains("同意") && !text.contains("不同意")) {
                                        agreeCount++;
                                    } else if (text.contains("不同意")) {
                                        disagreeCount++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // 兼容旧格式
            for (SurveyAnswer answer : answers) {
                List<SurveyAnswerDetail> details = surveyAnswerDetailMapper.selectByAnswerId(answer.getId());
                for (SurveyAnswerDetail detail : details) {
                    String text = detail.getAnswerText();
                    if (text != null && text.contains("意见：") && detail.getQuestionId() == null) {
                        if (text.contains("同意") && !text.contains("不同意")) {
                            agreeCount++;
                        } else if (text.contains("不同意")) {
                            disagreeCount++;
                        }
                    }
                }
            }
            
            Map<String, Integer> opinionCount = new HashMap<>();
            opinionCount.put("agree", agreeCount);
            opinionCount.put("disagree", disagreeCount);
            result.put("opinionCount", opinionCount);
            
            // 计算同意率
            int total = agreeCount + disagreeCount;
            result.put("agreeRate", total > 0 ? Math.round((double) agreeCount / total * 100) : 0);
        }
        
        // 获取各题目的统计（如果有）
        List<SurveyQuestion> allQuestions = surveyQuestionMapper.selectBySurveyId(surveyId);
        if (!allQuestions.isEmpty()) {
            List<Map<String, Object>> questionStats = new ArrayList<>();
            for (SurveyQuestion q : allQuestions) {
                Map<String, Object> qStat = new HashMap<>();
                qStat.put("questionId", q.getId());
                qStat.put("questionText", q.getQuestionText());
                qStat.put("questionType", q.getQuestionType());
                
                if (q.getQuestionType() != null && (q.getQuestionType() == 1 || q.getQuestionType() == 2)) {
                    // 单选/多选统计
                    List<SurveyOption> options = surveyOptionMapper.selectByQuestionId(q.getId());
                    Map<String, Integer> optionCounts = new HashMap<>();
                    for (SurveyOption opt : options) {
                        optionCounts.put(opt.getOptionText(), 0);
                    }
                    
                    // 统计每个选项的选择次数
                    for (SurveyAnswer answer : answers) {
                        List<SurveyAnswerDetail> details = surveyAnswerDetailMapper.selectByAnswerId(answer.getId());
                        for (SurveyAnswerDetail detail : details) {
                            if (q.getId() != null && q.getId().equals(detail.getQuestionId()) && detail.getAnswerText() != null) {
                                String[] selectedOpts = detail.getAnswerText().split(",");
                                for (String optText : selectedOpts) {
                                    optText = optText.trim();
                                    if (optionCounts.containsKey(optText)) {
           optionCounts.put(optText, optionCounts.get(optText) + 1);
                                    }
                                }
                            }
                        }
                    }
                    qStat.put("optionCounts", optionCounts);
                }
                
                questionStats.add(qStat);
            }
            result.put("questionStats", questionStats);
        }
        
        return result;
    }
}
