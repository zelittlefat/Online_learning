package com.education.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.education.system.entity.ActivitySubmission;
import com.education.system.service.ActivitySubmissionService;
import com.education.system.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 活动提交控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/submissions")
@CrossOrigin(origins = "http://localhost:5173")
public class SubmissionController {

    @Autowired
    private ActivitySubmissionService submissionService;
    
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 提交活动
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> submitActivity(@RequestBody Map<String, Object> submissionData) {
        try {
            log.info("Received submission data: {}", submissionData);
            
            ActivitySubmission submission = new ActivitySubmission();
            
            // 安全地获取并设置字段
            if (submissionData.get("activityId") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "activityId is required"));
            }
            if (submissionData.get("studentId") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "studentId is required"));
            }
            
            submission.setActivityId(Long.valueOf(submissionData.get("activityId").toString()));
            submission.setStudentId(Long.valueOf(submissionData.get("studentId").toString()));
            
            if (submissionData.get("submissionText") != null) {
                submission.setSubmissionText(submissionData.get("submissionText").toString());
            }
            
            if (submissionData.get("fileUrls") != null) {
                // 处理文件URL列表
                @SuppressWarnings("unchecked")
                List<String> fileUrls = (List<String>) submissionData.get("fileUrls");
                if (!fileUrls.isEmpty()) {
                    submission.setFileUrls(String.join(",", fileUrls));
                }
            }
            
            if (submissionData.get("submissionData") != null) {
                submission.setSubmissionData(submissionData.get("submissionData").toString());
            }
            
            ActivitySubmission created = submissionService.submitActivity(submission);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            log.error("Error submitting activity", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 评分提交
     */
    @PutMapping("/{id}/grade")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> gradeSubmission(
            @PathVariable Long id,
            @RequestBody Map<String, Object> gradingData,
            HttpServletRequest request) {
        
        try {
            if (gradingData.get("score") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "score is required"));
            }
            
            BigDecimal score = new BigDecimal(gradingData.get("score").toString());
            String feedback = gradingData.get("feedback") != null ? gradingData.get("feedback").toString() : "";
            
            // 从JWT token中获取用户ID
            String token = jwtUtil.getTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "No authorization token found"));
            }
            
            Long graderId = jwtUtil.getUserIdFromToken(token);
            if (graderId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Unable to extract user ID from token"));
            }
            
            ActivitySubmission graded = submissionService.gradeSubmission(id, score, feedback, graderId);
            if (graded != null) {
                return ResponseEntity.ok(graded);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error grading submission", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取提交详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ActivitySubmission> getSubmission(@PathVariable Long id) {
        ActivitySubmission submission = submissionService.getById(id);
        if (submission != null) {
            return ResponseEntity.ok(submission);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 获取活动的所有提交
     */
    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getSubmissionsByActivity(@PathVariable Long activityId) {
        List<ActivitySubmission> submissions = submissionService.getSubmissionsByActivity(activityId);
        return ResponseEntity.ok(submissions);
    }

    /**
     * 获取学生的所有提交（用于成绩查看）
     */
    @GetMapping("/student/{studentId}/all")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getAllStudentSubmissions(@PathVariable Long studentId) {
        try {
            List<ActivitySubmission> submissions = submissionService.getAllStudentSubmissions(studentId);
            return ResponseEntity.ok(submissions);
        } catch (Exception e) {
            log.error("Error fetching all student submissions", e);
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * 获取学生在特定课程的所有提交
     */
    @GetMapping("/student/{studentId}/course/{courseId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getStudentSubmissionsByCourse(
            @PathVariable Long studentId, 
            @PathVariable Long courseId) {
        try {
            List<ActivitySubmission> submissions = submissionService.getStudentSubmissionsByCourse(studentId, courseId);
            return ResponseEntity.ok(submissions);
        } catch (Exception e) {
            log.error("Error fetching student submissions by course", e);
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * 获取学生的所有提交
     */
    @GetMapping("/student/{studentId}/activity/{activityId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getStudentSubmissions(
            @PathVariable Long studentId, 
            @PathVariable Long activityId) {
        List<ActivitySubmission> submissions = submissionService.getStudentSubmissions(studentId, activityId);
        return ResponseEntity.ok(submissions);
    }

    /**
     * 获取特定学生在特定活动的提交
     */
    @GetMapping("/activity/{activityId}/student/{studentId}")
    public ResponseEntity<ActivitySubmission> getSubmissionByActivityAndStudent(
            @PathVariable Long activityId,
            @PathVariable Long studentId) {
        
        ActivitySubmission submission = submissionService.getStudentSubmission(studentId, activityId);
        if (submission != null) {
            return ResponseEntity.ok(submission);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 获取教师相关的所有提交
     */
    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<IPage<ActivitySubmission>> getPendingGradingForTeacher(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ActivitySubmission> pageParam = new Page<>(page, size);
        IPage<ActivitySubmission> submissions = submissionService.getPendingGrading(teacherId, pageParam);
        return ResponseEntity.ok(submissions);
    }

    /**
     * 获取需要评分的提交（分页）
     */
    @GetMapping("/grading/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<IPage<ActivitySubmission>> getSubmissionsForGrading(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "SUBMITTED") String status) {
        
        Page<ActivitySubmission> page = new Page<>(current, size);
        IPage<ActivitySubmission> submissions = submissionService.getPendingGrading(teacherId, page);
        return ResponseEntity.ok(submissions);
    }

    /**
     * 获取学生提交次数
     */
    @GetMapping("/attempts/activity/{activityId}/student/{studentId}")
    public ResponseEntity<Integer> getAttemptCount(
            @PathVariable Long activityId,
            @PathVariable Long studentId) {
        
        List<ActivitySubmission> submissions = submissionService.getStudentSubmissions(studentId, activityId);
        int count = submissions != null ? submissions.size() : 0;
        return ResponseEntity.ok(count);
    }

    /**
     * 获取活动提交统计
     */
    @GetMapping("/statistics/activity/{activityId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, Object>> getSubmissionStatistics(@PathVariable Long activityId) {
        // 获取活动的所有提交并计算统计信息
        List<ActivitySubmission> submissions = submissionService.getSubmissionsByActivity(activityId);
        Map<String, Object> statistics = new java.util.HashMap<>();
        statistics.put("totalSubmissions", submissions.size());
        statistics.put("gradedSubmissions", submissions.stream().filter(s -> "GRADED".equals(s.getStatus())).count());
        statistics.put("pendingSubmissions", submissions.stream().filter(s -> "SUBMITTED".equals(s.getStatus())).count());
        return ResponseEntity.ok(statistics);
    }

    /**
     * 获取学生学习进度
     */
    @GetMapping("/progress/student/{studentId}/course/{courseId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public ResponseEntity<Map<String, Object>> getStudentProgress(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        
        Map<String, Object> progress = submissionService.getStudentStatistics(studentId, courseId);
        return ResponseEntity.ok(progress);
    }

    /**
     * 退回提交
     */
    @PutMapping("/{id}/return")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Void> returnSubmission(
            @PathVariable Long id,
            @RequestParam String reason) {
        
        ActivitySubmission returned = submissionService.returnSubmissionToStudent(id, reason);
        if (returned != null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * 批量评分提交
     */
    @PutMapping("/batch-grade")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> batchGradeSubmissions(
            @RequestBody List<Map<String, Object>> gradingData,
            HttpServletRequest request) {
        
        try {
            // 从JWT token中获取用户ID
            String token = jwtUtil.getTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "No authorization token found"));
            }
            
            Long graderId = jwtUtil.getUserIdFromToken(token);
            if (graderId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Unable to extract user ID from token"));
            }
            
            List<ActivitySubmission> gradedSubmissions = submissionService.batchGradeSubmissions(gradingData, graderId);
            return ResponseEntity.ok(gradedSubmissions);
        } catch (Exception e) {
            log.error("Error batch grading submissions", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取活动最佳表现者
     */
    @GetMapping("/top-performers/activity/{activityId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getTopPerformers(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<ActivitySubmission> topPerformers = submissionService.getTopPerformers(activityId, limit);
        return ResponseEntity.ok(topPerformers);
    }

    /**
     * 获取课程的待打分提交
     */
    @GetMapping("/pending-grading/course/{courseId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getPendingGradingByCourse(@PathVariable Long courseId) {
        try {
            List<ActivitySubmission> pendingSubmissions = submissionService.getPendingGradingByCourse(courseId);
            return ResponseEntity.ok(pendingSubmissions);
        } catch (Exception e) {
            log.error("Error fetching pending grading for course", e);
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * 获取最近提交
     */
    @GetMapping("/recent/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<ActivitySubmission>> getRecentSubmissions(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "24") int hours) {
        
        List<ActivitySubmission> recentSubmissions = submissionService.getRecentSubmissions(teacherId, hours);
        return ResponseEntity.ok(recentSubmissions);
    }

    /**
     * 获取教师评分工作量
     */
    @GetMapping("/workload/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, Object>> getGradingWorkload(@PathVariable Long teacherId) {
        // 简化实现：计算待评分数量作为工作量
        Page<ActivitySubmission> page = new Page<>(1, Integer.MAX_VALUE);
        IPage<ActivitySubmission> submissions = submissionService.getPendingGrading(teacherId, page);
        Map<String, Object> workload = new java.util.HashMap<>();
        workload.put("pendingGrading", submissions.getTotal());
        workload.put("teacherId", teacherId);
        return ResponseEntity.ok(workload);
    }

    /**
     * 自动评分测验
     */
    @PutMapping("/{id}/auto-grade")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ActivitySubmission> autoGradeQuiz(@PathVariable Long id) {
        try {
            ActivitySubmission graded = submissionService.autoGradeSubmission(id);
            if (graded != null) {
                return ResponseEntity.ok(graded);
            }
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error auto-grading quiz", e);
            return ResponseEntity.badRequest().build();
        }
    }
}