package com.education.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.education.system.entity.ActivityFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 活动文件附件Mapper接口
 */
@Mapper
public interface ActivityFileMapper extends BaseMapper<ActivityFile> {

    /**
     * 根据活动ID查询文件列表
     */
    @Select("SELECT af.*, u.full_name as uploader_name " +
            "FROM activity_files af " +
            "LEFT JOIN users u ON af.uploaded_by = u.id " +
            "WHERE af.activity_id = #{activityId} AND af.is_active = true " +
            "ORDER BY af.upload_time ASC")
    List<ActivityFile> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 根据活动ID和上传者ID查询文件列表
     */
    @Select("SELECT af.*, u.full_name as uploader_name " +
            "FROM activity_files af " +
            "LEFT JOIN users u ON af.uploaded_by = u.id " +
            "WHERE af.activity_id = #{activityId} AND af.uploaded_by = #{uploaderId} AND af.is_active = true " +
            "ORDER BY af.upload_time ASC")
    List<ActivityFile> selectByActivityIdAndUploader(@Param("activityId") Long activityId, 
                                                   @Param("uploaderId") Long uploaderId);

    /**
     * 增加下载次数
     */
    @Update("UPDATE activity_files SET download_count = download_count + 1 WHERE id = #{fileId}")
    int incrementDownloadCount(@Param("fileId") Long fileId);

    /**
     * 根据存储文件名查询文件
     */
    @Select("SELECT af.*, u.full_name as uploader_name " +
            "FROM activity_files af " +
            "LEFT JOIN users u ON af.uploaded_by = u.id " +
            "WHERE af.stored_filename = #{storedFilename} AND af.is_active = true")
    ActivityFile selectByStoredFilename(@Param("storedFilename") String storedFilename);

    /**
     * 软删除文件
     */
    @Update("UPDATE activity_files SET is_active = false WHERE id = #{fileId}")
    int softDeleteById(@Param("fileId") Long fileId);
}