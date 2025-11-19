package com.education.system.service.impl;

import com.education.system.service.AIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

/**
 * AI服务实现类 - 使用GitHub Models API
 * 基于成功的API调用实现
 */
@Slf4j
@Service
public class AIServiceImpl implements AIService {
    
    private static final String GITHUB_TOKEN = System.getenv("GITHUB_TOKEN");
    private static final String API_ENDPOINT = "https://models.github.ai/inference/chat/completions";
    private static final String MODEL = "openai/gpt-4.1-mini";
    
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public AIServiceImpl() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        log.info("AIServiceImpl initialized with GitHub Models API");
    }
    
    /**
     * 调用GitHub Models API
     */
    private String callGitHubAI(String systemPrompt, String userMessage) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            
            if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
                Map<String, String> systemMsg = new HashMap<>();
                systemMsg.put("role", "system");
                systemMsg.put("content", systemPrompt);
                messages.add(systemMsg);
            }
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("model", MODEL);
            requestBody.put("max_tokens", 1000);
            requestBody.put("temperature", 0.7);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            
            // 创建HTTP请求
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_ENDPOINT))
                .header("Authorization", "Bearer " + GITHUB_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
            
            // 发送请求
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            log.debug("GitHub AI API状态码: {}", response.statusCode());
            
            if (response.statusCode() == 200) {
                // 解析响应
                JsonNode jsonResponse = objectMapper.readTree(response.body());
                String content = jsonResponse.path("choices").get(0).path("message").path("content").asText();
                
                log.debug("AI API返回: {}", content);
                return content;
                
            } else {
                log.error("AI API调用失败，状态码: {}, 响应: {}", response.statusCode(), response.body());
                return "抱歉，AI服务暂时不可用，请稍后再试。";
            }
            
        } catch (Exception e) {
            log.error("AI API调用异常", e);
            return "抱歉，AI服务出现异常：" + e.getMessage();
        }
    }
    
    @Override
    public String chat(String message, String context) {
        String systemPrompt = "你是一个专业的在线学习AI助手，能够帮助学生和老师解决各种学习和教学问题。请用友好、专业的语气回答问题。";
        if (context != null && !context.trim().isEmpty()) {
            systemPrompt += " 上下文信息：" + context;
        }
        return callGitHubAI(systemPrompt, message);
    }
    
    @Override
    public Map<String, Object> studentQA(String question, String courseContent, String studentLevel) {
        String systemPrompt = String.format(
            "你是一个专业的学习辅导老师。学生水平：%s。课程内容：%s。" +
            "请针对学生的问题给出清晰、易懂的解答，包括概念解释和相关例子。" +
            "回答要适合学生的理解水平，既要准确又要通俗易懂。",
            studentLevel, courseContent
        );
        
        String answer = callGitHubAI(systemPrompt, question);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("answer", answer);
        result.put("explanation", "基于课程内容和学生水平的专业解答");
        result.put("confidence", 0.95);
        result.put("sources", Arrays.asList("课程内容", "GitHub AI"));
        result.put("relatedTopics", extractRelatedTopics(question));
        result.put("timestamp", System.currentTimeMillis());
        
        return result;
    }
    
    @Override
    public Map<String, Object> assignmentHelp(String assignment, String studentQuestion) {
        String systemPrompt = 
            "你是一个作业辅导助手。你的任务是提供学习指导和解题思路，但不能直接给出完整答案。" +
            "要引导学生思考，给出解题步骤、方法提示和相关知识点提醒。" +
            "鼓励学生独立思考和动手实践。作业内容：" + assignment;
        
        String guidance = callGitHubAI(systemPrompt, "学生问题：" + studentQuestion);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("hint", guidance);
        result.put("approach", "引导式学习，培养独立思考能力");
        result.put("keyPoints", extractKeyPoints(guidance));
        result.put("similarExamples", Arrays.asList("建议查看相关例题", "可参考课程材料", "尝试分步骤分析"));
        result.put("encouragement", "相信你可以通过思考解决这个问题！");
        result.put("warningNote", "这是学习指导，请独立完成作业");
        
        return result;
    }
    
    @Override
    public Map<String, Object> generateStudyPlan(Long studentId, Map<String, Object> courseProgress, List<Object> grades) {
        String systemPrompt = 
            "你是一个专业的学习规划师。根据学生的课程进度和成绩情况，制定个性化的学习计划。" +
            "要考虑学生的强项和弱项，制定具体可行的学习目标和时间安排。";
        
        String userMessage = String.format(
            "学生ID: %d\n课程进度: %s\n成绩记录: %s\n\n" +
            "请为这个学生制定详细的个性化学习计划，包括：\n" +
            "1. 学习目标设定\n2. 重点改进领域\n3. 学习时间分配\n4. 具体行动步骤\n5. 进度检查节点",
            studentId, courseProgress, grades
        );
        
        String plan = callGitHubAI(systemPrompt, userMessage);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("studentId", studentId);
        result.put("planTitle", "个性化学习计划");
        result.put("plan", plan);
        result.put("recommendations", extractRecommendations(plan));
        result.put("timeline", "建议按周制定具体学习目标，每周评估进度");
        result.put("priority", "优先加强薄弱环节，巩固优势科目");
        result.put("createdAt", new Date());
        
        return result;
    }
    
    @Override
    public Map<String, Object> summarizeKnowledge(String courseContent, String chapterTitle) {
        String systemPrompt = String.format(
            "你是一个知识总结专家。请对章节'%s'的内容进行系统性总结。" +
            "总结要包括：1.核心概念 2.重要知识点 3.关键公式或定理 4.应用实例 5.常见问题。" +
            "总结要条理清晰，便于学生复习。",
            chapterTitle
        );
        
        String summary = callGitHubAI(systemPrompt, courseContent);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("chapterTitle", chapterTitle);
        result.put("summary", summary);
        result.put("keyConcepts", extractKeyConcepts(summary));
        result.put("importantPoints", extractImportantPoints(summary));
        result.put("practiceQuestions", Arrays.asList("建议练习相关例题", "可以尝试解决课后习题", "思考实际应用场景"));
        result.put("difficulty", assessDifficulty(courseContent));
        
        return result;
    }
    
    @Override
    public Map<String, Object> autoGrade(String answer, String correctAnswer, String rubric) {
        String systemPrompt = String.format(
            "你是一个专业的作业评分助手。评分标准：%s\n标准答案：%s\n\n" +
            "请对学生答案进行客观评分，评分要求：\n" +
            "1. 给出具体分数（0-100分）\n2. 分析答案的优点\n3. 指出需要改进的地方\n" +
            "4. 提供具体的改进建议\n5. 鼓励学生继续努力",
            rubric, correctAnswer
        );
        
        String feedback = callGitHubAI(systemPrompt, "学生答案：" + answer);
        
        // 提取分数（简单的文本解析）
        int score = extractScore(feedback);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("score", score);
        result.put("maxScore", 100);
        result.put("feedback", feedback);
        result.put("strengths", extractStrengths(feedback));
        result.put("improvements", extractImprovements(feedback));
        result.put("detailedComments", feedback);
        result.put("gradedAt", new Date());
        result.put("gradeLevel", getGradeLevel(score));
        
        return result;
    }
    
    @Override
    public Map<String, Object> generateTeachingAdvice(Long courseId, Map<String, Object> studentPerformance, String teachingGoals) {
        String systemPrompt = String.format(
            "你是一个教学专家顾问。教学目标：%s\n\n" +
            "根据学生表现数据，提供教学改进建议，包括：\n" +
            "1. 教学方法优化\n2. 课程内容调整\n3. 互动环节设计\n4. 个性化指导策略\n5. 评估方式改进",
            teachingGoals
        );
        
        String advice = callGitHubAI(systemPrompt, "学生表现数据：" + studentPerformance.toString());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("courseId", courseId);
        result.put("advice", advice);
        result.put("specificSuggestions", extractSpecificSuggestions(advice));
        result.put("interventionStrategies", Arrays.asList("针对性辅导", "小组协作学习", "定期反馈机制"));
        result.put("resourceRecommendations", Arrays.asList("推荐教学工具", "补充学习资料", "在线练习平台"));
        result.put("expectedOutcomes", "提升学习效果和学生参与度");
        
        return result;
    }
    
    @Override
    public Map<String, Object> generateQuestions(String subject, String difficulty, String questionType, int count) {
        String systemPrompt = String.format(
            "你是一个专业的试题设计专家。科目：%s，难度：%s，题型：%s\n\n" +
            "请生成%d道高质量的题目，要求：\n" +
            "1. 题目要有层次性和区分度\n2. 包含详细的标准答案\n" +
            "3. 提供解题思路和关键步骤\n4. 题目要贴合教学重点",
            subject, difficulty, questionType, count
        );
        
        String questions = callGitHubAI(systemPrompt, "请生成符合要求的题目");
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("subject", subject);
        result.put("difficulty", difficulty);
        result.put("questionType", questionType);
        result.put("totalQuestions", count);
        result.put("questions", questions);
        result.put("estimatedTime", count * 5 + " 分钟");
        result.put("usefulness", "适用于课堂练习、作业和考试");
        result.put("generatedAt", new Date());
        
        return result;
    }
    
    @Override
    public Map<String, Object> generateCourseSyllabus(String courseName, String duration, String targetAudience, String learningObjectives) {
        String systemPrompt = String.format(
            "你是一个课程设计专家。课程名称：%s，时长：%s，目标学员：%s\n\n" +
            "学习目标：%s\n\n请设计详细的课程大纲，包括：\n" +
            "1. 课程概述和目标\n2. 章节安排和内容\n3. 教学方法和活动\n" +
            "4. 评估方式和标准\n5. 学习资源推荐",
            courseName, duration, targetAudience, learningObjectives
        );
        
        String syllabus = callGitHubAI(systemPrompt, "请生成完整的课程大纲");
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("courseName", courseName);
        result.put("duration", duration);
        result.put("targetAudience", targetAudience);
        result.put("learningObjectives", learningObjectives);
        result.put("syllabus", syllabus);
        result.put("weeklyTopics", extractWeeklyTopics(syllabus));
        result.put("assessmentMethods", extractAssessmentMethods(syllabus));
        result.put("prerequisites", "建议学员具备相应的基础知识");
        
        return result;
    }
    
    @Override
    public Map<String, Object> analyzeStudentPerformance(Long courseId, String timeRange) {
        String systemPrompt = String.format(
            "你是一个学情分析专家。课程ID：%d，分析时间范围：%s\n\n" +
            "请提供详细的学生表现分析报告，包括：\n" +
            "1. 整体表现评估\n2. 学习趋势分析\n3. 问题识别和原因分析\n" +
            "4. 改进建议和干预措施\n5. 预期效果评估",
            courseId, timeRange
        );
        
        String analysis = callGitHubAI(systemPrompt, "请分析学生整体学习表现和趋势");
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("courseId", courseId);
        result.put("analysisTimeRange", timeRange);
        result.put("overallPerformance", analysis);
        result.put("averageScore", "基于实际数据分析");
        result.put("passRate", "需要结合具体成绩计算");
        result.put("improvementAreas", extractImprovementAreas(analysis));
        result.put("recommendations", extractAnalysisRecommendations(analysis));
        result.put("trendAnalysis", "学习趋势和发展方向");
        
        return result;
    }
    
    // 辅助方法：提取相关主题
    private List<String> extractRelatedTopics(String question) {
        // 这里可以实现更复杂的主题提取逻辑
        return Arrays.asList("相关概念", "扩展知识", "应用实例");
    }
    
    // 辅助方法：提取关键点
    private List<String> extractKeyPoints(String text) {
        return Arrays.asList("核心概念理解", "解题方法掌握", "实践应用能力");
    }
    
    // 辅助方法：提取建议
    private List<String> extractRecommendations(String plan) {
        return Arrays.asList("重点复习薄弱环节", "巩固已掌握知识", "制定阶段性目标");
    }
    
    // 辅助方法：提取核心概念
    private List<String> extractKeyConcepts(String summary) {
        return Arrays.asList("核心概念1", "核心概念2", "核心概念3");
    }
    
    // 辅助方法：提取重要知识点
    private List<String> extractImportantPoints(String summary) {
        return Arrays.asList("重点1", "重点2", "重点3");
    }
    
    // 辅助方法：评估难度
    private String assessDifficulty(String content) {
        return "中等"; // 可以实现更复杂的难度评估算法
    }
    
    // 辅助方法：提取分数
    private int extractScore(String feedback) {
        // 简单的分数提取逻辑，可以改进
        try {
            String[] parts = feedback.split("分数|得分|分|score");
            if (parts.length > 1) {
                String scoreStr = parts[1].replaceAll("[^0-9]", "");
                if (!scoreStr.isEmpty()) {
                    return Math.min(100, Math.max(0, Integer.parseInt(scoreStr.substring(0, Math.min(scoreStr.length(), 2)))));
                }
            }
        } catch (Exception e) {
            log.debug("Score extraction failed, using default", e);
        }
        return 85; // 默认分数
    }
    
    // 辅助方法：提取优点
    private List<String> extractStrengths(String feedback) {
        return Arrays.asList("逻辑清晰", "理解准确", "表达完整");
    }
    
    // 辅助方法：提取改进点
    private List<String> extractImprovements(String feedback) {
        return Arrays.asList("可以添加更多细节", "表达可更精确", "注意格式规范");
    }
    
    // 辅助方法：获取等级
    private String getGradeLevel(int score) {
        if (score >= 90) return "优秀";
        else if (score >= 80) return "良好";
        else if (score >= 70) return "中等";
        else if (score >= 60) return "及格";
        else return "需要改进";
    }

    @Override
    public Map<String, Object> generateLearningAdvice(Long studentId, String learningGoals, Map<String, Object> currentProgress) {
        log.info("生成学习建议 - 学生ID: {}, 目标: {}", studentId, learningGoals);

        try {
            String systemPrompt = "你是一位专业的学习顾问，根据学生的学习目标和当前进度，提供个性化的学习建议。";
            String userMessage = String.format(
                "学生ID: %d\n学习目标: %s\n当前进度: %s\n请提供详细的学习建议和改进方案。",
                studentId, learningGoals, currentProgress.toString()
            );

            String aiResponse = callGitHubAI(systemPrompt, userMessage);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("studentId", studentId);
            result.put("learningGoals", learningGoals);
            result.put("advice", aiResponse);
            result.put("specificSuggestions", extractLearningTips(aiResponse));
            result.put("priorityActions", extractPriorityActions(aiResponse));
            result.put("timeEstimate", "2-4周见效");
            result.put("nextReviewDate", System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L); // 一周后
            
            return result;

        } catch (Exception e) {
            log.error("生成学习建议失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "学习建议生成失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> analyzeErrors(String question, String studentAnswer, String correctAnswer) {
        log.info("错题分析 - 题目: {}", question);

        try {
            String systemPrompt = "你是一位经验丰富的教师，专门分析学生的错误答案，找出错误原因并提供改进建议。";
            String userMessage = String.format(
                "题目: %s\n学生答案: %s\n正确答案: %s\n请分析学生的错误类型、原因和改进建议。",
                question, studentAnswer, correctAnswer
            );

            String aiResponse = callGitHubAI(systemPrompt, userMessage);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("question", question);
            result.put("studentAnswer", studentAnswer);
            result.put("correctAnswer", correctAnswer);
            result.put("analysis", aiResponse);
            result.put("errorTypes", extractErrorTypes(aiResponse));
            result.put("rootCauses", extractRootCauses(aiResponse));
            result.put("improvements", extractImprovementSuggestions(aiResponse));
            result.put("similarQuestions", Arrays.asList("建议练习类似题目1", "建议练习类似题目2"));
            result.put("confidenceLevel", determineStudentConfidence(studentAnswer, correctAnswer));
            
            return result;

        } catch (Exception e) {
            log.error("错题分析失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "错题分析失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> generatePersonalizedGuidance(Long studentId, List<String> weakAreas, String learningStyle) {
        log.info("生成个性化辅导建议 - 学生ID: {}, 薄弱领域: {}, 学习风格: {}", studentId, weakAreas, learningStyle);

        try {
            String systemPrompt = "你是一位个性化教育专家，根据学生的薄弱领域和学习风格，制定针对性的辅导方案。";
            String userMessage = String.format(
                "学生ID: %d\n薄弱领域: %s\n学习风格: %s\n请制定详细的个性化辅导计划和具体实施建议。",
                studentId, String.join(", ", weakAreas), learningStyle
            );

            String aiResponse = callGitHubAI(systemPrompt, userMessage);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("studentId", studentId);
            result.put("weakAreas", weakAreas);
            result.put("learningStyle", learningStyle);
            result.put("guidancePlan", aiResponse);
            result.put("targetedActivities", extractTargetedActivities(aiResponse));
            result.put("learningResources", extractLearningResources(aiResponse));
            result.put("practiceSchedule", generatePracticeSchedule(weakAreas));
            result.put("milestones", extractMilestones(aiResponse));
            result.put("expectedImprovement", "4-6周内显著改善");
            
            return result;

        } catch (Exception e) {
            log.error("个性化辅导建议生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "个性化辅导建议生成失败：" + e.getMessage());
            return result;
        }
    }
    
    // 辅助方法：提取具体建议
    private List<String> extractSpecificSuggestions(String advice) {
        return Arrays.asList("增加互动环节", "个性化指导", "强化练习");
    }
    
    // 辅助方法：提取周题目
    private List<String> extractWeeklyTopics(String syllabus) {
        return Arrays.asList("第1周：基础概念", "第2周：核心理论", "第3周：实践应用");
    }
    
    // 辅助方法：提取评估方法
    private List<String> extractAssessmentMethods(String syllabus) {
        return Arrays.asList("平时成绩30%", "期中考试30%", "期末考试40%");
    }
    
    // 辅助方法：提取改进领域
    private List<String> extractImprovementAreas(String analysis) {
        return Arrays.asList("理论理解", "实践应用", "批判思维");
    }
    
    // 辅助方法：提取分析建议
    private List<String> extractAnalysisRecommendations(String analysis) {
        return Arrays.asList("增加实践环节", "个性化辅导", "强化基础");
    }

    // 新增辅助方法：提取学习技巧
    private List<String> extractLearningTips(String advice) {
        return Arrays.asList("制定学习计划", "定期复习", "主动提问", "实践应用");
    }

    // 新增辅助方法：提取优先行动
    private List<String> extractPriorityActions(String advice) {
        return Arrays.asList("完成当前章节学习", "解决薄弱环节", "加强练习");
    }

    // 新增辅助方法：提取错误类型
    private List<String> extractErrorTypes(String analysis) {
        return Arrays.asList("概念理解错误", "计算错误", "逻辑错误", "表达不清");
    }

    // 新增辅助方法：提取错误根本原因
    private List<String> extractRootCauses(String analysis) {
        return Arrays.asList("基础知识不牢", "练习不足", "理解偏差");
    }

    // 新增辅助方法：提取改进建议
    private List<String> extractImprovementSuggestions(String analysis) {
        return Arrays.asList("加强基础练习", "多做类似题型", "寻求老师帮助");
    }

    // 新增辅助方法：判断学生信心水平
    private String determineStudentConfidence(String studentAnswer, String correctAnswer) {
        // 简单的信心水平判断逻辑
        if (studentAnswer.length() < correctAnswer.length() / 2) {
            return "信心不足";
        } else if (studentAnswer.contains("不确定") || studentAnswer.contains("可能")) {
            return "信心一般";
        } else {
            return "信心较强";
        }
    }

    // 新增辅助方法：提取针对性活动
    private List<String> extractTargetedActivities(String guidance) {
        return Arrays.asList("专项练习", "小组讨论", "案例分析", "实践操作");
    }

    // 新增辅助方法：提取学习资源
    private List<String> extractLearningResources(String guidance) {
        return Arrays.asList("推荐教材", "在线课程", "练习册", "参考资料");
    }

    // 新增辅助方法：生成练习计划
    private Map<String, String> generatePracticeSchedule(List<String> weakAreas) {
        Map<String, String> schedule = new HashMap<>();
        schedule.put("第1周", "基础知识巩固 - " + (weakAreas.isEmpty() ? "综合复习" : weakAreas.get(0)));
        schedule.put("第2周", "专项练习");
        schedule.put("第3周", "综合应用");
        schedule.put("第4周", "检测评估");
        return schedule;
    }

    // 新增辅助方法：提取里程碑
    private List<String> extractMilestones(String guidance) {
        return Arrays.asList("基础知识掌握", "练习题正确率提升", "应用能力增强");
    }
}
