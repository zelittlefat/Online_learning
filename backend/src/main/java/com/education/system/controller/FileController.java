package com.education.system.controller;

import com.education.system.entity.ActivityFile;
import com.education.system.service.ActivityFileService;
import com.education.system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileController {

    @Autowired
    private ActivityFileService activityFileService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    private final List<String> allowedExtensions = Arrays.asList(
        "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
        "txt", "md", "jpg", "jpeg", "png", "gif", "bmp", "svg",
        "zip", "rar", "7z", "tar", "gz", "mp4", "avi", "mov"
    );

    private final long maxFileSize = 50 * 1024 * 1024; // 50MB

    /**
     * 上传文件到活动
     */
    @PostMapping("/upload/activity/{activityId}")
    public ResponseEntity<Map<String, Object>> uploadActivityFile(
            @PathVariable Long activityId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserIdFromAuth(authentication, request);
            ActivityFile savedFile = activityFileService.saveFile(activityId, file, userId);
            
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("data", convertToFileInfo(savedFile));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 批量上传文件到活动
     */
    @PostMapping("/upload/activity/{activityId}/multiple")
    public ResponseEntity<Map<String, Object>> uploadActivityFiles(
            @PathVariable Long activityId,
            @RequestParam("files") MultipartFile[] files,
            Authentication authentication,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("Uploading " + files.length + " files to activity: " + activityId);
            Long userId = getUserIdFromAuth(authentication, request);
            System.out.println("User ID: " + userId);
            
            List<ActivityFile> savedFiles = activityFileService.saveFiles(activityId, files, userId);
            System.out.println("Saved " + savedFiles.size() + " files successfully");
            
            List<Map<String, Object>> fileInfos = new ArrayList<>();
            savedFiles.forEach(file -> {
                Map<String, Object> fileInfo = convertToFileInfo(file);
                System.out.println("Uploaded file info: " + fileInfo);
                fileInfos.add(fileInfo);
            });
            
            response.put("success", true);
            response.put("message", savedFiles.size() + " 文件上传成功");
            response.put("data", fileInfos);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取活动的文件列表
     */
    @GetMapping("/list/activity/{activityId}")
    public ResponseEntity<Map<String, Object>> getActivityFiles(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("Getting files for activity: " + activityId);
            List<ActivityFile> files = activityFileService.getFilesByActivityId(activityId);
            System.out.println("Found " + files.size() + " files");
            
            List<Map<String, Object>> fileInfos = new ArrayList<>();
            files.forEach(file -> {
                Map<String, Object> fileInfo = convertToFileInfo(file);
                System.out.println("File info: " + fileInfo);
                fileInfos.add(fileInfo);
            });
            
            response.put("success", true);
            response.put("data", fileInfos);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "获取文件列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 下载活动文件
     */
    @GetMapping("/activity/{activityId}/{filename}")
    public ResponseEntity<Resource> downloadActivityFile(
            @PathVariable Long activityId,
            @PathVariable String filename) {
        
        try {
            ActivityFile activityFile = activityFileService.getFileByStoredFilename(filename);
            
            if (activityFile == null || !activityFile.getActivityId().equals(activityId)) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = Paths.get(activityFile.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // 增加下载次数
            activityFileService.incrementDownloadCount(activityFile.getId());

            // 确定文件的媒体类型
            String contentType = activityFile.getFileType();
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                       "attachment; filename=\"" + activityFile.getOriginalFilename() + "\"")
                .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 删除活动文件
     */
    @DeleteMapping("/activity/{fileId}")
    public ResponseEntity<Map<String, Object>> deleteActivityFile(
            @PathVariable Long fileId,
            Authentication authentication,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserIdFromAuth(authentication, request);
            boolean deleted = activityFileService.deleteFile(fileId, userId);
            
            if (deleted) {
                response.put("success", true);
                response.put("message", "文件删除成功");
            } else {
                response.put("success", false);
                response.put("message", "文件不存在或已被删除");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "文件删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============== 以下是原有的通用文件上传功能（保持向后兼容性） ==============

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", defaultValue = "general") String category) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证文件
            String validationError = validateFile(file);
            if (validationError != null) {
                response.put("success", false);
                response.put("message", validationError);
                return ResponseEntity.badRequest().body(response);
            }

            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir, category);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String uniqueFilename = timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + fileExtension;

            // 保存文件
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 构建文件信息
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("id", UUID.randomUUID().toString());
            fileInfo.put("fileName", originalFilename);
            fileInfo.put("storedFileName", uniqueFilename);
            fileInfo.put("filePath", filePath.toString());
            fileInfo.put("fileUrl", "/api/files/download/" + category + "/" + uniqueFilename);
            fileInfo.put("fileSize", file.getSize());
            fileInfo.put("fileType", file.getContentType());
            fileInfo.put("category", category);
            fileInfo.put("uploadTime", LocalDateTime.now().toString());

            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("data", fileInfo);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/upload-multiple")
    public ResponseEntity<Map<String, Object>> uploadMultipleFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "category", defaultValue = "general") String category) {
        
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> uploadedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try {
            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir, category);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            for (MultipartFile file : files) {
                try {
                    // 验证文件
                    String validationError = validateFile(file);
                    if (validationError != null) {
                        errors.add(file.getOriginalFilename() + ": " + validationError);
                        continue;
                    }

                    // 生成唯一文件名
                    String originalFilename = file.getOriginalFilename();
                    String fileExtension = getFileExtension(originalFilename);
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                    String uniqueFilename = timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + fileExtension;

                    // 保存文件
                    Path filePath = uploadPath.resolve(uniqueFilename);
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    // 构建文件信息
                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("id", UUID.randomUUID().toString());
                    fileInfo.put("fileName", originalFilename);
                    fileInfo.put("storedFileName", uniqueFilename);
                    fileInfo.put("filePath", filePath.toString());
                    fileInfo.put("fileUrl", "/api/files/download/" + category + "/" + uniqueFilename);
                    fileInfo.put("fileSize", file.getSize());
                    fileInfo.put("fileType", file.getContentType());
                    fileInfo.put("category", category);
                    fileInfo.put("uploadTime", LocalDateTime.now().toString());

                    uploadedFiles.add(fileInfo);

                } catch (IOException e) {
                    errors.add(file.getOriginalFilename() + ": " + e.getMessage());
                }
            }

            response.put("success", !uploadedFiles.isEmpty());
            response.put("message", uploadedFiles.size() + " 文件上传成功" + 
                (errors.isEmpty() ? "" : ", " + errors.size() + " 文件失败"));
            response.put("data", uploadedFiles);
            if (!errors.isEmpty()) {
                response.put("errors", errors);
            }

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/download/{category}/{filename}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String category,
            @PathVariable String filename) {
        
        try {
            Path filePath = Paths.get(uploadDir, category, filename);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // 确定文件的媒体类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{category}/{filename}")
    public ResponseEntity<Map<String, Object>> deleteFile(
            @PathVariable String category,
            @PathVariable String filename) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Path filePath = Paths.get(uploadDir, category, filename);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                response.put("success", true);
                response.put("message", "文件删除成功");
            } else {
                response.put("success", false);
                response.put("message", "文件不存在");
            }

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "文件删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/list/{category}")
    public ResponseEntity<Map<String, Object>> listFiles(@PathVariable String category) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> fileList = new ArrayList<>();
        
        try {
            Path uploadPath = Paths.get(uploadDir, category);
            
            if (Files.exists(uploadPath) && Files.isDirectory(uploadPath)) {
                Files.list(uploadPath)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            Map<String, Object> fileInfo = new HashMap<>();
                            fileInfo.put("fileName", path.getFileName().toString());
                            fileInfo.put("fileSize", Files.size(path));
                            fileInfo.put("lastModified", Files.getLastModifiedTime(path).toString());
                            fileInfo.put("fileUrl", "/api/files/download/" + category + "/" + path.getFileName().toString());
                            fileList.add(fileInfo);
                        } catch (IOException e) {
                            // 忽略无法读取的文件
                        }
                    });
            }

            response.put("success", true);
            response.put("data", fileList);
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "获取文件列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============== 辅助方法 ==============

    private Long getUserIdFromAuth(Authentication authentication, HttpServletRequest request) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("用户未认证");
        }
        
        // 尝试从JWT token中提取用户ID
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                return jwtUtil.getUserIdFromToken(token);
            }
        } catch (Exception e) {
            System.err.println("从JWT token获取用户ID失败: " + e.getMessage());
        }
        
        // 如果JWT解析失败，尝试其他方法
        String username = authentication.getName();
        try {
            return Long.parseLong(username);
        } catch (NumberFormatException e) {
            throw new RuntimeException("无法获取用户ID");
        }
    }

    private Map<String, Object> convertToFileInfo(ActivityFile activityFile) {
        Map<String, Object> fileInfo = new HashMap<>();
        fileInfo.put("id", activityFile.getId());
        fileInfo.put("activityId", activityFile.getActivityId());
        fileInfo.put("originalName", activityFile.getOriginalFilename());
        fileInfo.put("fileName", activityFile.getOriginalFilename());
        fileInfo.put("storedFileName", activityFile.getStoredFilename());
        fileInfo.put("fileSize", activityFile.getFileSize());
        fileInfo.put("fileType", activityFile.getFileType());
        fileInfo.put("extension", activityFile.getFileExtension());
        fileInfo.put("uploadTime", activityFile.getUploadTime());
        fileInfo.put("downloadUrl", "/api/files/activity/" + activityFile.getActivityId() + "/" + activityFile.getStoredFilename());
        fileInfo.put("downloadCount", activityFile.getDownloadCount());
        fileInfo.put("uploaderName", activityFile.getUploaderName());
        return fileInfo;
    }

    private String validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            return "文件不能为空";
        }

        if (file.getSize() > maxFileSize) {
            return "文件大小超过限制 (最大 50MB)";
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            return "无效的文件名";
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            return "不支持的文件类型: " + extension;
        }

        return null;
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}