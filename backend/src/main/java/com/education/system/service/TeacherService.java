package com.education.system.service;

import java.util.List;
import java.util.Map;

/**
 * 教师服务接口
 */
public interface TeacherService {
    
    /**
     * 获取教师的所有课程
     */
    List<Map<String, Object>> getTeacherCourses(Long teacherId);
    
    /**
     * 获取教师所有课程的学生列表
     */
    List<Map<String, Object>> getAllStudentsForTeacher(Long teacherId);
    
    /**
     * 获取教师统计信息
     */
    Map<String, Object> getTeacherStatistics(Long teacherId);
}