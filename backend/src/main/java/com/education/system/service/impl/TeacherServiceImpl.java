package com.education.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.education.system.entity.Course;
import com.education.system.entity.CourseEnrollment;
import com.education.system.entity.User;
import com.education.system.mapper.CourseMapper;
import com.education.system.mapper.CourseEnrollmentMapper;
import com.education.system.mapper.UserMapper;
import com.education.system.service.TeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 教师服务实现类
 */
@Slf4j
@Service
public class TeacherServiceImpl implements TeacherService {
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CourseEnrollmentMapper enrollmentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public List<Map<String, Object>> getTeacherCourses(Long teacherId) {
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        wrapper.eq("teacher_id", teacherId).eq("is_active", true);
        
        List<Course> courses = courseMapper.selectList(wrapper);
        
        return courses.stream().map(course -> {
            Map<String, Object> courseData = new HashMap<>();
            courseData.put("id", course.getId());
            courseData.put("title", course.getTitle());
            courseData.put("description", course.getDescription());
            courseData.put("createdAt", course.getCreatedAt());
            
            // 统计选课学生数
            QueryWrapper<CourseEnrollment> enrollmentWrapper = new QueryWrapper<>();
            enrollmentWrapper.eq("course_id", course.getId()).eq("status", "ACTIVE");
            long studentCount = enrollmentMapper.selectCount(enrollmentWrapper);
            courseData.put("studentCount", studentCount);
            
            return courseData;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<Map<String, Object>> getAllStudentsForTeacher(Long teacherId) {
        // 获取教师的所有课程
        QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("teacher_id", teacherId).eq("is_active", true);
        List<Course> courses = courseMapper.selectList(courseWrapper);
        
        if (courses.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取所有课程的学生
        Set<Long> studentIds = new HashSet<>();
        for (Course course : courses) {
            QueryWrapper<CourseEnrollment> enrollmentWrapper = new QueryWrapper<>();
            enrollmentWrapper.eq("course_id", course.getId()).eq("status", "ACTIVE");
            List<CourseEnrollment> enrollments = enrollmentMapper.selectList(enrollmentWrapper);
            
            studentIds.addAll(enrollments.stream()
                .map(CourseEnrollment::getStudentId)
                .collect(Collectors.toSet()));
        }
        
        if (studentIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取学生信息
        List<User> students = userMapper.selectBatchIds(studentIds);
        
        return students.stream().map(student -> {
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("id", student.getId());
            studentData.put("username", student.getUsername());
            studentData.put("email", student.getEmail());
            studentData.put("fullName", student.getFullName());
            studentData.put("createdAt", student.getCreatedAt());
            
            // 统计学生的课程数
            QueryWrapper<CourseEnrollment> enrollmentWrapper = new QueryWrapper<>();
            enrollmentWrapper.eq("student_id", student.getId()).eq("status", "ACTIVE");
            long courseCount = enrollmentMapper.selectCount(enrollmentWrapper);
            studentData.put("courseCount", courseCount);
            
            return studentData;
        }).collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getTeacherStatistics(Long teacherId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取课程数量
        QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("teacher_id", teacherId).eq("is_active", true);
        long courseCount = courseMapper.selectCount(courseWrapper);
        statistics.put("totalCourses", courseCount);
        
        // 获取学生总数（去重）
        List<Map<String, Object>> students = getAllStudentsForTeacher(teacherId);
        statistics.put("totalStudents", students.size());
        
        return statistics;
    }
}