package com.education.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动文件附件实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("activity_files")
public class ActivityFile {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 原始文件名
     */
    @TableField("original_filename")
    private String originalFilename;

    /**
     * 存储文件名（服务器上的文件名）
     */
    @TableField("stored_filename")
    private String storedFilename;

    /**
     * 文件路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件类型（MIME类型）
     */
    @TableField("file_type")
    private String fileType;

    /**
     * 文件扩展名
     */
    @TableField("file_extension")
    private String fileExtension;

    /**
     * 上传时间
     */
    @TableField(value = "upload_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;

    /**
     * 上传者ID
     */
    @TableField("uploaded_by")
    private Long uploadedBy;

    /**
     * 是否活跃
     */
    @TableField("is_active")
    private Boolean isActive;

    /**
     * 下载次数
     */
    @TableField("download_count")
    private Integer downloadCount;

    // 非数据库字段
    /**
     * 上传者姓名（关联查询时使用）
     */
    @TableField(exist = false)
    private String uploaderName;

    /**
     * 下载URL
     */
    @TableField(exist = false)
    private String downloadUrl;

    public ActivityFile() {
        this.isActive = true;
        this.downloadCount = 0;
        this.uploadTime = LocalDateTime.now();
    }

    public ActivityFile(Long activityId, String originalFilename, String storedFilename, 
                       String filePath, Long fileSize, String fileType, String fileExtension, 
                       Long uploadedBy) {
        this();
        this.activityId = activityId;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.fileType = fileType;
        this.fileExtension = fileExtension;
        this.uploadedBy = uploadedBy;
    }
}