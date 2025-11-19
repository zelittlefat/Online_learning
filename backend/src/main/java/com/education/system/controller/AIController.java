package com.education.system.controller;

import com.education.system.service.AIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI功能控制器
 * 提供学生端和教师端的AI功能接口
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI功能", description = "智能学习助手和教学辅助功能")
@CrossOrigin(origins = "*")
public class AIController {

    @Autowired
    private AIService aiService;

    // ================== 通用功能 ==================

    @PostMapping("/chat")
    @Operation(summary = "AI智能对话", description = "通用的AI对话功能，支持各种学习和教学问题")
    public ResponseEntity<Map<String, Object>> chat(
            @Parameter(description = "用户消息") @RequestParam String message,
            @Parameter(description = "上下文信息") @RequestParam(required = false) String context) {
        
        log.info("AI对话请求 - 消息: {}", message);
        
        try {
            String response = aiService.chat(message, context);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "AI对话成功");
            result.put("response", response);
            result.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("AI对话失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "AI对话失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    // ================== 学生端功能 ==================

    @PostMapping("/student/qa")
    @Operation(summary = "学生问答助手", description = "针对课程内容的智能问答")
    public ResponseEntity<Map<String, Object>> studentQA(
            @Parameter(description = "学生问题") @RequestParam String question,
            @Parameter(description = "课程内容") @RequestParam String courseContent,
            @Parameter(description = "学生水平") @RequestParam(defaultValue = "初学者") String studentLevel) {
        
        log.info("学生问答请求 - 问题: {}, 学生水平: {}", question, studentLevel);
        
        try {
            Map<String, Object> result = aiService.studentQA(question, courseContent, studentLevel);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("学生问答失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "问答功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/student/assignment-help")
    @Operation(summary = "作业辅导助手", description = "提供作业解题思路和学习指导")
    public ResponseEntity<Map<String, Object>> assignmentHelp(
            @Parameter(description = "作业内容") @RequestParam String assignment,
            @Parameter(description = "学生问题") @RequestParam String studentQuestion) {
        
        log.info("作业辅导请求 - 作业: {}, 问题: {}", assignment, studentQuestion);
        
        try {
            Map<String, Object> result = aiService.assignmentHelp(assignment, studentQuestion);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("作业辅导失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "作业辅导功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/student/study-plan")
    @Operation(summary = "个性化学习计划", description = "根据学生情况生成个性化学习建议")
    public ResponseEntity<Map<String, Object>> generateStudyPlan(
            @Parameter(description = "学生ID") @RequestParam Long studentId,
            @Parameter(description = "课程进度") @RequestBody Map<String, Object> courseProgress,
            @Parameter(description = "成绩记录") @RequestParam(required = false) List<Object> grades) {
        
        log.info("学习计划生成请求 - 学生ID: {}", studentId);
        
        try {
            Map<String, Object> result = aiService.generateStudyPlan(studentId, courseProgress, grades);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("学习计划生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "学习计划生成失败：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/student/knowledge-summary")
    @Operation(summary = "知识点总结", description = "自动总结课程章节的重点内容")
    public ResponseEntity<Map<String, Object>> summarizeKnowledge(
            @Parameter(description = "课程内容") @RequestParam String courseContent,
            @Parameter(description = "章节标题") @RequestParam String chapterTitle) {
        
        log.info("知识总结请求 - 章节: {}", chapterTitle);
        
        try {
            Map<String, Object> result = aiService.summarizeKnowledge(courseContent, chapterTitle);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("知识总结失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "知识总结功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    // ================== 教师端功能 ==================

    @PostMapping("/teacher/auto-grade")
    @Operation(summary = "自动评分", description = "AI自动批改作业并提供详细反馈")
    public ResponseEntity<Map<String, Object>> autoGrade(
            @Parameter(description = "学生答案") @RequestParam String answer,
            @Parameter(description = "标准答案") @RequestParam String correctAnswer,
            @Parameter(description = "评分标准") @RequestParam String rubric) {
        
        log.info("自动评分请求 - 答案长度: {}", answer.length());
        
        try {
            Map<String, Object> result = aiService.autoGrade(answer, correctAnswer, rubric);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("自动评分失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "自动评分功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/teacher/teaching-advice")
    @Operation(summary = "教学建议", description = "根据学生表现提供教学改进建议")
    public ResponseEntity<Map<String, Object>> generateTeachingAdvice(
            @Parameter(description = "课程ID") @RequestParam Long courseId,
            @Parameter(description = "学生表现数据") @RequestBody Map<String, Object> studentPerformance,
            @Parameter(description = "教学目标") @RequestParam String teachingGoals) {
        
        log.info("教学建议请求 - 课程ID: {}", courseId);
        
        try {
            Map<String, Object> result = aiService.generateTeachingAdvice(courseId, studentPerformance, teachingGoals);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("教学建议生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "教学建议功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/teacher/generate-questions")
    @Operation(summary = "试题生成", description = "自动生成各类型的练习题和考试题")
    public ResponseEntity<Map<String, Object>> generateQuestions(
            @Parameter(description = "科目") @RequestParam String subject,
            @Parameter(description = "难度等级") @RequestParam String difficulty,
            @Parameter(description = "题目类型") @RequestParam String questionType,
            @Parameter(description = "题目数量") @RequestParam(defaultValue = "5") int count) {
        
        log.info("试题生成请求 - 科目: {}, 难度: {}, 类型: {}, 数量: {}", subject, difficulty, questionType, count);
        
        try {
            Map<String, Object> result = aiService.generateQuestions(subject, difficulty, questionType, count);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("试题生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "试题生成功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/teacher/course-syllabus")
    @Operation(summary = "课程大纲生成", description = "智能生成结构化的课程教学大纲")
    public ResponseEntity<Map<String, Object>> generateCourseSyllabus(
            @Parameter(description = "课程名称") @RequestParam String courseName,
            @Parameter(description = "课程时长") @RequestParam String duration,
            @Parameter(description = "目标学生") @RequestParam String targetAudience,
            @Parameter(description = "学习目标") @RequestParam String learningObjectives) {
        
        log.info("课程大纲生成请求 - 课程: {}, 时长: {}", courseName, duration);
        
        try {
            Map<String, Object> result = aiService.generateCourseSyllabus(courseName, duration, targetAudience, learningObjectives);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("课程大纲生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "课程大纲生成功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/teacher/student-analysis")
    @Operation(summary = "学情分析", description = "深度分析学生学习情况和班级整体表现")
    public ResponseEntity<Map<String, Object>> analyzeStudentPerformance(
            @Parameter(description = "课程ID") @RequestParam Long courseId,
            @Parameter(description = "分析时间范围") @RequestParam String timeRange) {
        
        log.info("学情分析请求 - 课程ID: {}, 时间范围: {}", courseId, timeRange);
        
        try {
            Map<String, Object> result = aiService.analyzeStudentPerformance(courseId, timeRange);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("学情分析失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "学情分析功能暂时不可用：" + e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    // ================== 功能列表和状态 ==================

    @GetMapping("/features")
    @Operation(summary = "获取AI功能列表", description = "返回所有可用的AI功能和描述")
    public ResponseEntity<Map<String, Object>> getAIFeatures() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        
        Map<String, Object> studentFeatures = new HashMap<>();
        studentFeatures.put("智能问答助手", "针对课程内容的专业答疑，支持各学科问题解答");
        studentFeatures.put("作业辅导", "提供解题思路和学习指导，培养独立思考能力");
        studentFeatures.put("学习计划生成", "根据个人情况定制专属学习计划和目标");
        studentFeatures.put("知识点总结", "自动提炼课程重点，帮助高效复习");
        studentFeatures.put("学习建议", "基于学习表现给出改进建议和方法");
        studentFeatures.put("错题分析", "深度分析错误原因，提供针对性改进方案");
        
        Map<String, Object> teacherFeatures = new HashMap<>();
        teacherFeatures.put("自动批改作业", "AI智能评分，提供详细反馈和改进建议");
        teacherFeatures.put("试题生成器", "根据教学要求自动生成各类型题目");
        teacherFeatures.put("教学建议", "基于学生表现优化教学策略和方法");
        teacherFeatures.put("课程大纲生成", "智能设计结构化教学计划和安排");
        teacherFeatures.put("学情分析报告", "深度分析班级学习状况和趋势");
        teacherFeatures.put("个性化辅导建议", "为不同学生提供针对性指导方案");
        
        result.put("studentFeatures", studentFeatures);
        result.put("teacherFeatures", teacherFeatures);
        result.put("totalFeatures", studentFeatures.size() + teacherFeatures.size());
        result.put("status", "所有功能已上线并可正常使用");
        result.put("apiVersion", "v1.0");
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status")
    @Operation(summary = "AI服务状态检查", description = "检查AI服务的运行状态和可用性")
    public ResponseEntity<Map<String, Object>> getAIStatus() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 测试AI服务连通性
            String testResponse = aiService.chat("测试连接", "系统状态检查");
            
            result.put("success", true);
            result.put("status", "AI服务运行正常");
            result.put("provider", "GitHub Models API");
            result.put("model", "openai/gpt-4.1-mini");
            result.put("connectivity", "正常");
            result.put("lastCheck", System.currentTimeMillis());
            result.put("features", "所有功能可用");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("status", "AI服务异常");
            result.put("error", e.getMessage());
            result.put("suggestion", "请检查网络连接或联系管理员");
        }
        
        return ResponseEntity.ok(result);
    }

    // ================== 错误处理 ==================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("AI控制器异常", e);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "AI服务暂时不可用");
        result.put("error", e.getMessage());
        result.put("suggestion", "请稍后重试或联系技术支持");
        result.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(500).body(result);
    }
}