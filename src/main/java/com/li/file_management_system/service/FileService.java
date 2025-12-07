package com.li.file_management_system.service;

import com.li.file_management_system.model.entity.File;
import com.li.file_management_system.model.vo.FileVO;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
* @author Asus
* @description 针对表【file】的数据库操作Service
* @createDate 2025-12-07 12:16:08
*/
public interface FileService extends IService<File> {
    
    /**
     * 上传文件
     *
     * @param bucketId 存储桶ID
     * @param prefix 文件前缀（目录路径）
     * @param file 文件
     * @param userId 用户ID
     * @return 文件信息
     * @throws IOException IO异常
     */
    FileVO uploadFile(Integer bucketId, String prefix, MultipartFile file, int userId) throws IOException;
    
    /**
     * 查询文件列表
     *
     * @param bucketId 存储桶ID
     * @param prefix 文件前缀（目录路径）
     * @param userId 用户ID
     * @return 文件列表
     */
    List<FileVO> listFiles(Integer bucketId, String prefix, int userId);
    
    /**
     * 下载文件
     *
     * @param fileId 文件ID
     * @param userId 用户ID
     * @return 文件字节数组
     * @throws IOException IO异常
     */
    byte[] downloadFile(Integer fileId, int userId) throws IOException;
    
    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws IOException IO异常
     */
    boolean deleteFile(Integer fileId, int userId) throws IOException;
    
    /**
     * 根据文件ID获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    File getFileById(Integer fileId);
}