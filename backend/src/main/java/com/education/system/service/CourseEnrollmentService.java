package com.education.system.service;

import com.education.system.entity.CourseEnrollment;
import java.util.List;

/**
 * 课程选课服务接口
 */
public interface CourseEnrollmentService {
    
    /**
     * 学生选课
     */
    CourseEnrollment enrollCourse(Long studentId, Long courseId);
    
    /**
     * 获取学生的所有选课记录
     */
    List<CourseEnrollment> getStudentEnrollments(Long studentId);
    
    /**
     * 获取课程的所有选课记录
     */
    List<CourseEnrollment> getCourseEnrollments(Long courseId);
    
    /**
     * 根据课程ID列表获取选课记录
     */
    List<CourseEnrollment> getEnrollmentsByCourseIds(List<Long> courseIds);
    
    /**
     * 获取学生在指定课程中的选课记录
     */
    List<CourseEnrollment> getStudentEnrollmentsByCourseIds(Long studentId, List<Long> courseIds);
    
    /**
     * 更新学习进度
     */
    void updateProgress(Long enrollmentId, Integer progress);
    
    /**
     * 更新最终成绩
     */
    void updateFinalGrade(Long enrollmentId, Double grade);
    
    /**
     * 退课
     */
    void dropCourse(Long enrollmentId);
    
    /**
     * 完成课程
     */
    void completeCourse(Long enrollmentId);
    
    /**
     * 检查学生是否已选课
     */
    boolean isEnrolled(Long studentId, Long courseId);
    
    /**
     * 获取课程的学生总数
     */
    Long getStudentCount(Long courseId);
}