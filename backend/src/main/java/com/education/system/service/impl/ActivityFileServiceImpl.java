package com.education.system.service.impl;

import com.education.system.entity.ActivityFile;
import com.education.system.mapper.ActivityFileMapper;
import com.education.system.service.ActivityFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 活动文件附件服务实现类
 */
@Service
public class ActivityFileServiceImpl implements ActivityFileService {

    @Autowired
    private ActivityFileMapper activityFileMapper;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    private final List<String> allowedExtensions = Arrays.asList(
        "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
        "txt", "md", "jpg", "jpeg", "png", "gif", "bmp", "svg",
        "zip", "rar", "7z", "tar", "gz", "mp4", "avi", "mov"
    );

    private final long maxFileSize = 50 * 1024 * 1024; // 50MB

    @Override
    public ActivityFile saveFile(Long activityId, MultipartFile file, Long uploaderId) {
        try {
            // 验证文件
            validateFile(file);

            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir, "activities", String.valueOf(activityId));
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String storedFilename = timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + fileExtension;

            // 保存文件到磁盘
            Path filePath = uploadPath.resolve(storedFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 创建数据库记录
            ActivityFile activityFile = new ActivityFile(
                activityId,
                originalFilename,
                storedFilename,
                filePath.toString(),
                file.getSize(),
                file.getContentType(),
                fileExtension,
                uploaderId
            );

            // 保存到数据库
            activityFileMapper.insert(activityFile);

            // 设置下载URL
            activityFile.setDownloadUrl("/api/files/activity/" + activityId + "/" + storedFilename);

            return activityFile;

        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ActivityFile> saveFiles(Long activityId, MultipartFile[] files, Long uploaderId) {
        List<ActivityFile> savedFiles = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                ActivityFile savedFile = saveFile(activityId, file, uploaderId);
                savedFiles.add(savedFile);
            }
        }
        return savedFiles;
    }

    @Override
    public List<ActivityFile> getFilesByActivityId(Long activityId) {
        List<ActivityFile> files = activityFileMapper.selectByActivityId(activityId);
        
        // 设置下载URL
        files.forEach(file -> {
            file.setDownloadUrl("/api/files/activity/" + activityId + "/" + file.getStoredFilename());
        });
        
        return files;
    }

    @Override
    public ActivityFile getFileById(Long fileId) {
        ActivityFile file = activityFileMapper.selectById(fileId);
        if (file != null && file.getIsActive()) {
            file.setDownloadUrl("/api/files/activity/" + file.getActivityId() + "/" + file.getStoredFilename());
        }
        return file;
    }

    @Override
    public ActivityFile getFileByStoredFilename(String storedFilename) {
        ActivityFile file = activityFileMapper.selectByStoredFilename(storedFilename);
        if (file != null && file.getIsActive()) {
            file.setDownloadUrl("/api/files/activity/" + file.getActivityId() + "/" + file.getStoredFilename());
        }
        return file;
    }

    @Override
    public boolean deleteFile(Long fileId, Long userId) {
        ActivityFile file = activityFileMapper.selectById(fileId);
        if (file == null || !file.getIsActive()) {
            return false;
        }

        // 检查权限（只有上传者可以删除）
        if (!file.getUploadedBy().equals(userId)) {
            throw new RuntimeException("您没有权限删除此文件");
        }

        // 软删除数据库记录
        int result = activityFileMapper.softDeleteById(fileId);

        // 删除物理文件
        if (result > 0) {
            try {
                Path filePath = Paths.get(file.getFilePath());
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            } catch (IOException e) {
                // 记录日志但不抛出异常，因为数据库记录已经删除
                System.err.println("删除物理文件失败: " + e.getMessage());
            }
        }

        return result > 0;
    }

    @Override
    public void incrementDownloadCount(Long fileId) {
        activityFileMapper.incrementDownloadCount(fileId);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("文件大小超过限制 (最大 50MB)");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            throw new RuntimeException("无效的文件名");
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new RuntimeException("不支持的文件类型: " + extension);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}