package com.education.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生选课实体类
 */
@TableName("course_enrollments")
public class CourseEnrollment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("student_id")
    private Long studentId;
    
    @TableField("course_id")
    private Long courseId;
    
    @TableField("enrollment_date")
    private LocalDateTime enrollmentDate;
    
    @TableField("completion_percentage")
    private BigDecimal completionPercentage;
    
    private EnrollmentStatus status;
    
    @TableField("final_grade")
    private BigDecimal finalGrade;
    
    @TableField("certificate_url")
    private String certificateUrl;
    
    // 便于前端使用的字段（非数据库字段）
    @TableField(exist = false)
    private Integer progress; // 进度百分比
    
    @TableField(exist = false)
    private Double grade; // 成绩
    
    // 选课状态枚举
    public enum EnrollmentStatus {
        ACTIVE, COMPLETED, DROPPED
    }
    
    // 构造函数
    public CourseEnrollment() {}
    
    public CourseEnrollment(Long studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = LocalDateTime.now();
        this.completionPercentage = BigDecimal.ZERO;
        this.status = EnrollmentStatus.ACTIVE;
    }
    
    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public Long getCourseId() {
        return courseId;
    }
    
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
    
    public LocalDateTime getEnrollmentDate() {
        return enrollmentDate;
    }
    
    public void setEnrollmentDate(LocalDateTime enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public EnrollmentStatus getStatus() {
        return status;
    }
    
    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }
    
    public BigDecimal getFinalGrade() {
        return finalGrade;
    }
    
    public void setFinalGrade(BigDecimal finalGrade) {
        this.finalGrade = finalGrade;
    }
    
    public Integer getProgress() {
        if (progress != null) {
            return progress;
        }
        // 如果没有设置progress，从 completionPercentage 计算
        if (completionPercentage != null) {
            return completionPercentage.intValue();
        }
        return 0;
    }
    
    public void setProgress(Integer progress) {
        this.progress = progress;
        if (progress != null) {
            this.completionPercentage = BigDecimal.valueOf(progress);
        }
    }
    
    public Double getGrade() {
        if (grade != null) {
            return grade;
        }
        // 如果没有设置grade，从 finalGrade 计算
        if (finalGrade != null) {
            return finalGrade.doubleValue();
        }
        return null;
    }
    
    public void setGrade(Double grade) {
        this.grade = grade;
        if (grade != null) {
            this.finalGrade = BigDecimal.valueOf(grade);
        }
    }
    
    public String getCertificateUrl() {
        return certificateUrl;
    }
    
    public void setCertificateUrl(String certificateUrl) {
        this.certificateUrl = certificateUrl;
    }
    
    @Override
    public String toString() {
        return "CourseEnrollment{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", courseId=" + courseId +
                ", status=" + status +
                ", completionPercentage=" + completionPercentage +
                '}';
    }
}