package com.education.system.service;

import com.education.system.entity.ActivityFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 活动文件附件服务接口
 */
public interface ActivityFileService {

    /**
     * 保存文件到活动
     */
    ActivityFile saveFile(Long activityId, MultipartFile file, Long uploaderId);

    /**
     * 根据活动ID获取文件列表
     */
    List<ActivityFile> getFilesByActivityId(Long activityId);

    /**
     * 根据文件ID获取文件信息
     */
    ActivityFile getFileById(Long fileId);

    /**
     * 根据存储文件名获取文件信息
     */
    ActivityFile getFileByStoredFilename(String storedFilename);

    /**
     * 删除文件
     */
    boolean deleteFile(Long fileId, Long userId);

    /**
     * 增加下载次数
     */
    void incrementDownloadCount(Long fileId);

    /**
     * 批量保存文件到活动
     */
    List<ActivityFile> saveFiles(Long activityId, MultipartFile[] files, Long uploaderId);
}