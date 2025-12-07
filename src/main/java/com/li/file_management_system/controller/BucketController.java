package com.li.file_management_system.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.li.file_management_system.common.BaseResponse;
import com.li.file_management_system.common.ResultUtils;
import com.li.file_management_system.exception.BusinessException;
import com.li.file_management_system.model.dto.BucketCreateRequest;
import com.li.file_management_system.model.vo.BucketVO;
import com.li.file_management_system.service.BucketService;
import com.li.file_management_system.common.ErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bucket")
public class BucketController {

    @Autowired
    private BucketService bucketService;

    /**
     * 创建存储桶
     *
     * @param bucketCreateRequest 存储桶创建请求参数
     * @return 存储桶信息
     */
    @PostMapping("/create")
    public BaseResponse<BucketVO> createBucket(@RequestBody BucketCreateRequest bucketCreateRequest) {
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        BucketVO bucketVO = bucketService.createBucket(bucketCreateRequest, userId);
        return ResultUtils.success(bucketVO);
    }

    /**
     * 获取我的存储桶列表
     *
     * @return 存储桶列表
     */
    @GetMapping("/list")
    public BaseResponse<List<BucketVO>> listMyBuckets() {
        // 验证用户是否登录
        if (!StpUtil.isLogin()) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        
        // 获取当前登录用户ID
        int userId = StpUtil.getLoginIdAsInt();
        
        List<BucketVO> bucketVOList = bucketService.listMyBuckets(userId);
        return ResultUtils.success(bucketVOList);
    }
}