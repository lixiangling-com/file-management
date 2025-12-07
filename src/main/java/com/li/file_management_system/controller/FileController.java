package com.li.file_management_system.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.li.file_management_system.common.BaseResponse;
import com.li.file_management_system.common.ResultUtils;
import com.li.file_management_system.exception.BusinessException;
import com.li.file_management_system.model.entity.File;
import com.li.file_management_system.model.vo.FileVO;
import com.li.file_management_system.service.FileService;
import com.li.file_management_system.common.ErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 上传文件
     *
     * @param bucketId 存储桶ID
     * @param prefix 文件前缀（目录路径）
     * @param file 文件
     * @return 文件信息
     */
    @PostMapping("/upload")
    public BaseResponse<FileVO> uploadFile(
            @RequestParam("bucketId") Integer bucketId,
            @RequestParam(value = "prefix", defaultValue = "") String prefix,
            @RequestParam("file") MultipartFile file) throws IOException {
        
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        FileVO fileVO = fileService.uploadFile(bucketId, prefix, file, userId);
        return ResultUtils.success(fileVO);
    }

    /**
     * 查询文件列表
     *
     * @param bucketId 存储桶ID
     * @param prefix 文件前缀（目录路径）
     * @return 文件列表
     */
    @GetMapping("/list")
    public BaseResponse<List<FileVO>> listFiles(
            @RequestParam("bucketId") Integer bucketId,
            @RequestParam(value = "prefix", defaultValue = "") String prefix) {
        
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        List<FileVO> fileVOList = fileService.listFiles(bucketId, prefix, userId);
        return ResultUtils.success(fileVOList);
    }
    
    /**
     * 下载文件
     *
     * @param fileId 文件ID
     * @return 文件下载流
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Integer fileId) throws IOException {
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        // 先获取文件信息以获取文件名
        File fileEntity = fileService.getFileById(fileId);
        String fileName = (fileEntity != null) ? fileEntity.getName() : "download-file";
        
        byte[] fileContent = fileService.downloadFile(fileId, userId);
        
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", fileName);
        headers.setContentLength(fileContent.length);
        
        return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
    }
    
    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{fileId}")
    public BaseResponse<Boolean> deleteFile(@PathVariable Integer fileId) throws IOException {
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        boolean result = fileService.deleteFile(fileId, userId);
        return ResultUtils.success(result);
    }
}