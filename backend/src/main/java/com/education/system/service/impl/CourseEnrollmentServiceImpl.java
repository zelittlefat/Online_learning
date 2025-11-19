package com.education.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.education.system.entity.CourseEnrollment;
import com.education.system.mapper.CourseEnrollmentMapper;
import com.education.system.service.CourseEnrollmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程选课服务实现类
 */
@Slf4j
@Service
public class CourseEnrollmentServiceImpl extends ServiceImpl<CourseEnrollmentMapper, CourseEnrollment> 
        implements CourseEnrollmentService {

    @Override
    @Transactional
    public CourseEnrollment enrollCourse(Long studentId, Long courseId) {
        // 检查是否已经选课
        if (isEnrolled(studentId, courseId)) {
            throw new RuntimeException("学生已经选修了该课程");
        }
        
        CourseEnrollment enrollment = new CourseEnrollment(studentId, courseId);
        save(enrollment);
        log.info("学生 {} 成功选修课程 {}", studentId, courseId);
        return enrollment;
    }

    @Override
    public List<CourseEnrollment> getStudentEnrollments(Long studentId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId)
               .orderByDesc("enrollment_date");
        return list(wrapper);
    }

    @Override
    public List<CourseEnrollment> getCourseEnrollments(Long courseId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId)
               .orderByDesc("enrollment_date");
        return list(wrapper);
    }

    @Override
    public List<CourseEnrollment> getEnrollmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return List.of();
        }
        
        try {
            return baseMapper.selectByCourseIds(courseIds);
        } catch (Exception e) {
            log.warn("通过CourseIds查询选课记录失败，使用备用方案: {}", e.getMessage());
            QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
            wrapper.in("course_id", courseIds)
                   .orderByDesc("enrollment_date");
            return list(wrapper);
        }
    }

    @Override
    public List<CourseEnrollment> getStudentEnrollmentsByCourseIds(Long studentId, List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return List.of();
        }
        
        try {
            return baseMapper.selectStudentEnrollmentsByCourseIds(studentId, courseIds);
        } catch (Exception e) {
            log.warn("通过StudentId和CourseIds查询选课记录失败，使用备用方案: {}", e.getMessage());
            QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
            wrapper.eq("student_id", studentId)
                   .in("course_id", courseIds)
                   .orderByDesc("enrollment_date");
            return list(wrapper);
        }
    }

    @Override
    @Transactional
    public void updateProgress(Long enrollmentId, Integer progress) {
        CourseEnrollment enrollment = getById(enrollmentId);
        if (enrollment != null) {
            enrollment.setProgress(progress);
            updateById(enrollment);
            log.info("更新选课记录 {} 的进度为 {}%", enrollmentId, progress);
        }
    }

    @Override
    @Transactional
    public void updateFinalGrade(Long enrollmentId, Double grade) {
        CourseEnrollment enrollment = getById(enrollmentId);
        if (enrollment != null) {
            enrollment.setGrade(grade);
            updateById(enrollment);
            log.info("更新选课记录 {} 的最终成绩为 {}", enrollmentId, grade);
        }
    }

    @Override
    @Transactional
    public void dropCourse(Long enrollmentId) {
        CourseEnrollment enrollment = getById(enrollmentId);
        if (enrollment != null) {
            enrollment.setStatus(CourseEnrollment.EnrollmentStatus.DROPPED);
            updateById(enrollment);
            log.info("学生退选课程，选课记录ID: {}", enrollmentId);
        }
    }

    @Override
    @Transactional
    public void completeCourse(Long enrollmentId) {
        CourseEnrollment enrollment = getById(enrollmentId);
        if (enrollment != null) {
            enrollment.setStatus(CourseEnrollment.EnrollmentStatus.COMPLETED);
            enrollment.setProgress(100);
            updateById(enrollment);
            log.info("学生完成课程，选课记录ID: {}", enrollmentId);
        }
    }

    @Override
    public boolean isEnrolled(Long studentId, Long courseId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId)
               .eq("course_id", courseId);
        return count(wrapper) > 0;
    }

    @Override
    public Long getStudentCount(Long courseId) {
        try {
            return baseMapper.countStudentsByCourseId(courseId);
        } catch (Exception e) {
            log.warn("查询课程学生总数失败，使用备用方案: {}", e.getMessage());
            QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
            wrapper.eq("course_id", courseId)
                   .eq("status", CourseEnrollment.EnrollmentStatus.ACTIVE);
            return count(wrapper);
        }
    }
}