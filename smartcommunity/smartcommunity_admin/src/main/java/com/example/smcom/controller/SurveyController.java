package com.example.smcom.controller;

import com.example.smcom.common.Result;
import com.example.smcom.exception.BusinessException;
import com.example.smcom.pojo.Survey;
import com.example.smcom.pojo.SurveyAnswer;
import com.example.smcom.pojo.SurveyQuestion;
import com.example.smcom.service.SurveyService;
import com.example.smcom.util.JwtUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/survey")
public class SurveyController {

    @Autowired
    private SurveyService surveyService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Result<Survey> create(@RequestBody Survey survey) {
        Survey created = surveyService.create(survey);
        return Result.success("创建成功", created);
    }

    @GetMapping("/{id}")
    public Result<Survey> getById(@PathVariable Long id) {
        Survey survey = surveyService.getById(id);
        if (survey == null) {
            return Result.error("问卷不存在");
        }
        return Result.success(survey);
    }

    @GetMapping("/list")
    public Result<PageInfo<Survey>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Survey> surveys;
        // 同时支持关键词和状态筛选
        if ((keyword != null && !keyword.trim().isEmpty()) || status != null) {
            surveys = surveyService.getByKeywordAndStatus(keyword, status);
        } else {
            surveys = surveyService.getAll();
        }
        return Result.success(new PageInfo<>(surveys));
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Survey survey) {
        survey.setId(id);
        surveyService.update(survey);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/publish")
    public Result<String> publish(@PathVariable Long id) {
        surveyService.publish(id);
        return Result.success("发布成功");
    }

    @PutMapping("/{id}/end")
    public Result<String> end(@PathVariable Long id) {
        surveyService.end(id);
        return Result.success("已结束");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        surveyService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("draft", surveyService.countByStatus(0));
        stats.put("ongoing", surveyService.countByStatus(1));
        stats.put("ended", surveyService.countByStatus(2));
        return Result.success(stats);
    }
    
    /**
     * 获取问卷详细统计
     */
    @GetMapping("/{id}/statistics")
    public Result<Map<String, Object>> getSurveyStatistics(@PathVariable Long id) {
        Map<String, Object> stats = surveyService.getSurveyStatistics(id);
        return Result.success(stats);
    }

    // ==================== 用户端接口 ====================

    /**
     * 获取可参与的问卷列表（进行中的问卷）
     */
    @GetMapping("/available")
    public Result<List<Survey>> getAvailable() {
        List<Survey> surveys = surveyService.getByStatus(1); // 状态1=进行中
        return Result.success(surveys);
    }

    /**
     * 获取问卷题目（含选项）
     */
    @GetMapping("/{id}/questions")
    public Result<List<Map<String, Object>>> getQuestions(@PathVariable Long id) {
        List<Map<String, Object>> questions = surveyService.getQuestionsWithOptions(id);
        return Result.success(questions);
    }

    /**
     * 提交问卷答案
     */
    @PostMapping("/{id}/submit")
    public Result<String> submitSurvey(
            @PathVariable Long id,
            @RequestBody Map<String, Object> submitData,
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token获取用户信息
        Long customerId = null;
        String customerName = null;
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                customerId = jwtUtil.getUserIdFromToken(token);
                customerName = jwtUtil.getUserNameFromToken(token);
            }
        }

        // 获取答案列表（可能为空）
        @SuppressWarnings("unchecked")
        List<Object> answers = submitData.get("answers") != null 
                             ? (List<Object>) submitData.get("answers") : new ArrayList<>();

        // 根据问卷类型处理不同提交方式
        Integer surveyType = submitData.get("surveyType") != null 
                           ? ((Number) submitData.get("surveyType")).intValue() : 3;
        
        if (surveyType == 1) {
            // 满意度调查
            Integer satisfactionLevel = submitData.get("satisfactionLevel") != null 
                                      ? ((Number) submitData.get("satisfactionLevel")).intValue() : null;
            if (satisfactionLevel == null) {
                throw new BusinessException(400, "请选择满意程度");
            }
            String comment = submitData.get("comment") != null ? submitData.get("comment").toString() : null;
            surveyService.submitSatisfaction(id, customerId, customerName, satisfactionLevel, comment, answers);
        } else if (surveyType == 2) {
            // 意见征集
            Boolean isAgree = submitData.get("isAgree") != null 
                            ? Boolean.valueOf(submitData.get("isAgree").toString()) : null;
            if (isAgree == null) {
                throw new BusinessException(400, "请选择是否同意");
            }
            String comment = submitData.get("comment") != null ? submitData.get("comment").toString() : null;
            surveyService.submitOpinion(id, customerId, customerName, isAgree, comment, answers);
        } else {
            // 其他类型问卷 - 如果问卷有题目才检查答案
            // 即使answers为空也允许提交（问卷可能没有题目）
            surveyService.submitAnswer(id, customerId, customerName, answers);
        }
        
        return Result.success("提交成功");
    }

    /**
     * 获取用户参与记录
     */
    @GetMapping("/my-submissions")
    public Result<List<Map<String, Object>>> getMySubmissions(
            @RequestHeader(value = "Authorization", required = false) String token) {
        // 从token获取用户ID
        Long customerId = null;
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                customerId = jwtUtil.getUserIdFromToken(token);
            }
        }
        if (customerId == null) {
    throw new BusinessException(401, "请先登录");
        }

        List<Map<String, Object>> submissions = surveyService.getSubmissionsByCustomerId(customerId);
        return Result.success(submissions);
    }
}
