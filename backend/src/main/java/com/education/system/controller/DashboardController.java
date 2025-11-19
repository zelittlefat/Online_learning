package com.education.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.education.system.entity.Course;
import com.education.system.entity.CourseActivity;
import com.education.system.entity.ActivitySubmission;
import com.education.system.entity.CourseEnrollment;
import com.education.system.service.CourseActivityService;
import com.education.system.service.ActivitySubmissionService;
import com.education.system.service.CourseService;
import com.education.system.service.StudentService;
import com.education.system.mapper.CourseMapper;
import com.education.system.mapper.CourseEnrollmentMapper;
import com.education.system.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {
    
    @Autowired
    private CourseActivityService courseActivityService;
    
    @Autowired
    private ActivitySubmissionService submissionService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CourseEnrollmentMapper enrollmentMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                return jwtUtil.getUserIdFromToken(token);
            }
        } catch (Exception e) {
            log.error("获取用户ID失败: ", e);
        }
        return null;
    }
    
    @GetMapping("/teacher/dashboard")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, Object>> getTeacherDashboard(HttpServletRequest request) {
        try {
            Long teacherId = getUserIdFromRequest(request);
            if (teacherId == null) {
                log.error("无法获取教师ID");
                return ResponseEntity.badRequest().build();
            }
            
            log.info("获取教师Dashboard数据，教师ID: {}", teacherId);
            Map<String, Object> dashboard = new HashMap<>();
            
            // 获取课程数量 - 简化实现
            try {
                QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
                courseWrapper.eq("teacher_id", teacherId).eq("is_active", true);
                long courseCount = courseMapper.selectCount(courseWrapper);
                dashboard.put("totalCourses", courseCount);
            } catch (Exception e) {
                log.error("获取课程数量失败: ", e);
                dashboard.put("totalCourses", 0);
            }
            
            // 获取学生总数 - 简化实现
            try {
                QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
                courseWrapper.eq("teacher_id", teacherId).eq("is_active", true);
                List<Course> courses = courseMapper.selectList(courseWrapper);
                
                Set<Long> studentIds = new HashSet<>();
                for (Course course : courses) {
                    QueryWrapper<CourseEnrollment> enrollmentWrapper = new QueryWrapper<>();
                    enrollmentWrapper.eq("course_id", course.getId()).eq("status", "ACTIVE");
                    List<CourseEnrollment> enrollments = enrollmentMapper.selectList(enrollmentWrapper);
                    studentIds.addAll(enrollments.stream()
                        .map(CourseEnrollment::getStudentId)
                        .collect(Collectors.toSet()));
                }
                dashboard.put("totalStudents", studentIds.size());
            } catch (Exception e) {
                log.error("获取学生总数失败: ", e);
                dashboard.put("totalStudents", 0);
            }
            
            // 获取待批改的作业数量 - 简化实现
            try {
                QueryWrapper<ActivitySubmission> submissionWrapper = new QueryWrapper<>();
                submissionWrapper.eq("status", "SUBMITTED");
                List<ActivitySubmission> allPending = submissionService.list(submissionWrapper);
                
                // 过滤出该教师的活动的提交
                long pendingCount = allPending.stream()
                    .filter(submission -> {
                        try {
                            CourseActivity activity = courseActivityService.getById(submission.getActivityId());
                            return activity != null && teacherId.equals(activity.getTeacherId());
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .count();
                dashboard.put("pendingGrading", pendingCount);
            } catch (Exception e) {
                log.error("获取待批改数量失败: ", e);
                dashboard.put("pendingGrading", 0);
            }
            
            // 获取最近的提交 - 简化实现
            try {
                QueryWrapper<ActivitySubmission> recentWrapper = new QueryWrapper<>();
                recentWrapper.orderByDesc("submitted_at").last("LIMIT 10");
                List<ActivitySubmission> recentSubmissions = submissionService.list(recentWrapper);
                
                // 过滤并转换数据
                List<Map<String, Object>> recentSubmissionsData = recentSubmissions.stream()
                    .filter(submission -> {
                        try {
                            CourseActivity activity = courseActivityService.getById(submission.getActivityId());
                            return activity != null && teacherId.equals(activity.getTeacherId());
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .limit(5)
                    .map(submission -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", submission.getId());
                        data.put("studentId", submission.getStudentId());
                        data.put("activityId", submission.getActivityId());
                        data.put("status", submission.getStatus());
                        data.put("score", submission.getScore());
                        data.put("submittedAt", submission.getSubmittedAt());
                        return data;
                    })
                    .collect(Collectors.toList());
                dashboard.put("recentSubmissions", recentSubmissionsData);
            } catch (Exception e) {
                log.error("获取最近提交失败: ", e);
                dashboard.put("recentSubmissions", new ArrayList<>());
            }
            
            // 获取即将到期的活动 - 简化实现
            try {
                QueryWrapper<CourseActivity> activityWrapper = new QueryWrapper<>();
                activityWrapper.eq("teacher_id", teacherId)
                    .eq("is_published", true)
                    .gt("due_date", LocalDateTime.now())
                    .lt("due_date", LocalDateTime.now().plusDays(2))
                    .orderByAsc("due_date");
                List<CourseActivity> upcomingActivities = courseActivityService.list(activityWrapper);
                
                List<Map<String, Object>> upcomingData = upcomingActivities.stream().map(activity -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", activity.getId());
                    data.put("title", activity.getTitle());
                    data.put("dueDate", activity.getDueDate());
                    data.put("activityType", activity.getActivityType());
                    return data;
                }).collect(Collectors.toList());
                dashboard.put("upcomingActivities", upcomingData);
            } catch (Exception e) {
                log.error("获取即将到期活动失败: ", e);
                dashboard.put("upcomingActivities", new ArrayList<>());
            }
            
            // 基本统计信息
            dashboard.put("totalActivities", 0);
            dashboard.put("publishedActivities", 0);
            
            log.info("成功获取教师Dashboard数据: {}", dashboard);
            return ResponseEntity.ok(dashboard);
            
        } catch (Exception e) {
            log.error("获取教师Dashboard数据失败", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @GetMapping("/student/dashboard")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getStudentDashboard(HttpServletRequest request) {
        try {
            Long studentId = getUserIdFromRequest(request);
            if (studentId == null) {
                log.error("无法获取学生ID");
                return ResponseEntity.badRequest().build();
            }
            
            log.info("获取学生Dashboard数据，学生ID: {}", studentId);
            Map<String, Object> dashboard = new HashMap<>();
            
            // 获取学生课程 - 简化实现
            try {
                List<Map<String, Object>> courses = studentService.getStudentCourses(studentId);
                dashboard.put("totalCourses", courses.size());
            } catch (Exception e) {
                log.error("获取学生课程失败: ", e);
                dashboard.put("totalCourses", 0);
            }
            
            // 获取学生活动 - 简化实现
            try {
                List<CourseActivity> activities = courseActivityService.getActivitiesForStudent(studentId, null);
                dashboard.put("totalActivities", activities.size());
                
                // 计算待完成活动数量
                long pendingActivities = activities.stream()
                    .filter(activity -> activity.getDueDate() != null && 
                            activity.getDueDate().isAfter(LocalDateTime.now()))
                    .count();
                dashboard.put("pendingActivities", pendingActivities);
                
                // 获取最近活动
                List<Map<String, Object>> recentActivities = activities.stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .limit(5)
                    .map(activity -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", activity.getId());
                        data.put("title", activity.getTitle());
                        data.put("activityType", activity.getActivityType());
                        data.put("dueDate", activity.getDueDate());
                        data.put("courseName", activity.getCourseName());
                        data.put("status", "NOT_SUBMITTED"); // 简化状态
                        data.put("score", null);
                        return data;
                    }).collect(Collectors.toList());
                dashboard.put("recentActivities", recentActivities);
                
                // 获取即将到期的活动
                List<Map<String, Object>> upcomingDeadlines = activities.stream()
                    .filter(activity -> activity.getDueDate() != null && 
                            activity.getDueDate().isAfter(LocalDateTime.now()) &&
                            activity.getDueDate().isBefore(LocalDateTime.now().plusDays(7)))
                    .sorted(Comparator.comparing(CourseActivity::getDueDate))
                    .limit(5)
                    .map(activity -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", activity.getId());
                        data.put("title", activity.getTitle());
                        data.put("dueDate", activity.getDueDate());
                        data.put("courseName", activity.getCourseName());
                        return data;
                    }).collect(Collectors.toList());
                dashboard.put("upcomingDeadlines", upcomingDeadlines);
                
            } catch (Exception e) {
                log.error("获取学生活动失败: ", e);
                dashboard.put("totalActivities", 0);
                dashboard.put("pendingActivities", 0);
                dashboard.put("recentActivities", new ArrayList<>());
                dashboard.put("upcomingDeadlines", new ArrayList<>());
            }
            
            // 获取学生提交记录 - 简化实现
            try {
                List<ActivitySubmission> submissions = submissionService.getAllStudentSubmissions(studentId);
                
                // 计算平均分
                double averageScore = submissions.stream()
                    .filter(s -> s.getScore() != null && "GRADED".equals(s.getStatus()))
                    .mapToDouble(s -> s.getScore().doubleValue())
                    .average()
                    .orElse(0.0);
                dashboard.put("averageGrade", Math.round(averageScore * 10.0) / 10.0);
                
                // 计算完成活动数
                long completedActivities = submissions.stream()
                    .filter(s -> "GRADED".equals(s.getStatus()))
                    .count();
                dashboard.put("completedActivities", completedActivities);
                
            } catch (Exception e) {
                log.error("获取学生提交记录失败: ", e);
                dashboard.put("averageGrade", 0.0);
                dashboard.put("completedActivities", 0);
            }
            
            log.info("成功获取学生Dashboard数据: {}", dashboard);
            return ResponseEntity.ok(dashboard);
            
        } catch (Exception e) {
            log.error("获取学生Dashboard数据失败", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}