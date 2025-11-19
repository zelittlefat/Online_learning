package com.education.system.service;

import java.util.List;
import java.util.Map;

/**
 * AI服务接口
 * 定义智能学习助手和教学辅助功能
 */
public interface AIService {

    /**
     * 通用AI对话功能
     * @param message 用户消息
     * @param context 上下文信息
     * @return AI回复
     */
    String chat(String message, String context);

    // ================== 学生端功能 ==================

    /**
     * 学生智能问答
     * @param question 学生问题
     * @param courseContent 课程内容
     * @param studentLevel 学生水平
     * @return 问答结果
     */
    Map<String, Object> studentQA(String question, String courseContent, String studentLevel);

    /**
     * 作业辅导助手
     * @param assignment 作业内容
     * @param studentQuestion 学生问题
     * @return 辅导结果
     */
    Map<String, Object> assignmentHelp(String assignment, String studentQuestion);

    /**
     * 生成个性化学习计划
     * @param studentId 学生ID
     * @param courseProgress 课程进度
     * @param grades 成绩记录
     * @return 学习计划
     */
    Map<String, Object> generateStudyPlan(Long studentId, Map<String, Object> courseProgress, List<Object> grades);

    /**
     * 知识点总结
     * @param courseContent 课程内容
     * @param chapterTitle 章节标题
     * @return 总结结果
     */
    Map<String, Object> summarizeKnowledge(String courseContent, String chapterTitle);

    /**
     * 学习建议生成
     * @param studentId 学生ID
     * @param learningGoals 学习目标
     * @param currentProgress 当前进度
     * @return 学习建议
     */
    Map<String, Object> generateLearningAdvice(Long studentId, String learningGoals, Map<String, Object> currentProgress);

    /**
     * 错题分析
     * @param question 题目内容
     * @param studentAnswer 学生答案
     * @param correctAnswer 正确答案
     * @return 分析结果
     */
    Map<String, Object> analyzeErrors(String question, String studentAnswer, String correctAnswer);

    // ================== 教师端功能 ==================

    /**
     * 自动批改作业
     * @param answer 学生答案
     * @param correctAnswer 标准答案
     * @param rubric 评分标准
     * @return 评分结果
     */
    Map<String, Object> autoGrade(String answer, String correctAnswer, String rubric);

    /**
     * 生成教学建议
     * @param courseId 课程ID
     * @param studentPerformance 学生表现数据
     * @param teachingGoals 教学目标
     * @return 教学建议
     */
    Map<String, Object> generateTeachingAdvice(Long courseId, Map<String, Object> studentPerformance, String teachingGoals);

    /**
     * 自动生成试题
     * @param subject 科目
     * @param difficulty 难度等级
     * @param questionType 题目类型
     * @param count 题目数量
     * @return 生成的试题
     */
    Map<String, Object> generateQuestions(String subject, String difficulty, String questionType, int count);

    /**
     * 生成课程大纲
     * @param courseName 课程名称
     * @param duration 课程时长
     * @param targetAudience 目标学生
     * @param learningObjectives 学习目标
     * @return 课程大纲
     */
    Map<String, Object> generateCourseSyllabus(String courseName, String duration, String targetAudience, String learningObjectives);

    /**
     * 学情分析
     * @param courseId 课程ID
     * @param timeRange 分析时间范围
     * @return 分析报告
     */
    Map<String, Object> analyzeStudentPerformance(Long courseId, String timeRange);

    /**
     * 个性化辅导建议
     * @param studentId 学生ID
     * @param weakAreas 薄弱领域
     * @param learningStyle 学习风格
     * @return 辅导建议
     */
    Map<String, Object> generatePersonalizedGuidance(Long studentId, List<String> weakAreas, String learningStyle);
}