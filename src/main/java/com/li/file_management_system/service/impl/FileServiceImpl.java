package com.li.file_management_system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.li.file_management_system.common.ErrorCode;
import com.li.file_management_system.exception.BusinessException;
import com.li.file_management_system.exception.ThrowUtils;
import com.li.file_management_system.mapper.FileMapper;
import com.li.file_management_system.model.entity.Bucket;
import com.li.file_management_system.model.entity.File;
import com.li.file_management_system.model.vo.FileVO;
import com.li.file_management_system.service.BucketService;
import com.li.file_management_system.service.FileService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;

/**
* @author Asus
* @description 针对表【file】的数据库操作Service实现
* @createDate 2025-12-07 12:16:08
*/
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, File>
    implements FileService{
    
    @Autowired
    private BucketService bucketService;
    
    @Value("${file.root}")
    private String fileRootPath;

    @Override
    public FileVO uploadFile(Integer bucketId, String prefix, MultipartFile file, int userId) throws IOException {
        // 参数校验
        ThrowUtils.throwIf(bucketId == null, ErrorCode.PARAMS_ERROR, "存储桶ID不能为空");
        ThrowUtils.throwIf(file == null || file.isEmpty(), ErrorCode.PARAMS_ERROR, "文件不能为空");
        
        // 检查存储桶是否存在且属于当前用户
        Bucket bucket = bucketService.checkBucketPermission(bucketId, userId);
        
        // 创建文件存储目录
        Path bucketPath = Paths.get(fileRootPath, bucket.getId().toString());
        if (!Files.exists(bucketPath)) {
            Files.createDirectories(bucketPath);
        }
        
        // 构造完整的文件路径
        Path filePath = bucketPath.resolve(prefix).resolve(file.getOriginalFilename());
        if (!filePath.startsWith(bucketPath)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件路径不合法");
        }
        
        // 如果目录不存在则创建
        if (!Files.exists(filePath.getParent())) {
            Files.createDirectories(filePath.getParent());
        }
        
        // 保存文件到本地
        file.transferTo(filePath.toFile());
        
        // 保存文件信息到数据库
        File fileInfo = new File();
        fileInfo.setBucketId(bucketId);
        fileInfo.setPrefix(prefix);
        fileInfo.setName(file.getOriginalFilename());
        fileInfo.setSize(file.getSize());
        fileInfo.setPath(filePath.toString());
        
        boolean saveResult = this.save(fileInfo);
        ThrowUtils.throwIf(!saveResult, ErrorCode.OPERATION_ERROR, "文件上传失败");
        
        // 转换为FileVO
        FileVO fileVO = new FileVO();
        BeanUtils.copyProperties(fileInfo, fileVO);
        return fileVO;
    }

    @Override
    public List<FileVO> listFiles(Integer bucketId, String prefix, int userId) {
        // 参数校验
        ThrowUtils.throwIf(bucketId == null, ErrorCode.PARAMS_ERROR, "存储桶ID不能为空");
        
        // 检查存储桶是否存在且属于当前用户
        bucketService.checkBucketPermission(bucketId, userId);
        
        // 查询文件列表
        QueryWrapper<File> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("bucket_id", bucketId);
        if (prefix != null) {
            queryWrapper.eq("prefix", prefix);
        }
        List<File> fileList = this.list(queryWrapper);
        
        // 转换为FileVO列表
        List<FileVO> fileVOList = new ArrayList<>();
        for (File file : fileList) {
            FileVO fileVO = new FileVO();
            BeanUtils.copyProperties(file, fileVO);
            fileVOList.add(fileVO);
        }
        
        return fileVOList;
    }
    
    @Override
    public byte[] downloadFile(Integer fileId, int userId) throws IOException {
        // 参数校验
        ThrowUtils.throwIf(fileId == null, ErrorCode.PARAMS_ERROR, "文件ID不能为空");
        
        // 查询文件信息
        File file = this.getById(fileId);
        ThrowUtils.throwIf(file == null, ErrorCode.NOT_FOUND_ERROR, "文件不存在");
        
        // 检查存储桶是否存在且属于当前用户
        bucketService.checkBucketPermission(file.getBucketId(), userId);
        
        // 读取文件内容
        Path filePath = Paths.get(file.getPath());
        try {
            return Files.readAllBytes(filePath);
        } catch (java.io.IOException e) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件在磁盘上不存在");
        }
    }
    
    @Override
    public boolean deleteFile(Integer fileId, int userId) throws IOException {
        // 参数校验
        ThrowUtils.throwIf(fileId == null, ErrorCode.PARAMS_ERROR, "文件ID不能为空");
        
        // 查询文件信息
        File file = this.getById(fileId);
        ThrowUtils.throwIf(file == null, ErrorCode.NOT_FOUND_ERROR, "文件不存在");
        
        // 检查存储桶是否存在且属于当前用户
        bucketService.checkBucketPermission(file.getBucketId(), userId);
        
        // 删除磁盘上的文件
        Path filePath = Paths.get(file.getPath());
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "删除文件失败：" + e.getMessage());
        }
        
        // 删除数据库记录
        boolean removeResult = this.removeById(fileId);
        ThrowUtils.throwIf(!removeResult, ErrorCode.OPERATION_ERROR, "删除文件记录失败");
        
        return true;
    }
    
    @Override
    public File getFileById(Integer fileId) {
        return this.getById(fileId);
    }
}