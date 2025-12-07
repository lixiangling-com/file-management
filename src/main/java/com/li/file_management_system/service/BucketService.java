package com.li.file_management_system.service;

import com.li.file_management_system.model.dto.BucketCreateRequest;
import com.li.file_management_system.model.entity.Bucket;
import com.li.file_management_system.model.vo.BucketVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author Asus
* @description 针对表【bucket】的数据库操作Service
* @createDate 2025-12-07 12:15:53
*/
public interface BucketService extends IService<Bucket> {
    
    /**
     * 创建存储桶
     *
     * @param bucketCreateRequest 存储桶创建请求参数
     * @param userId 用户ID
     * @return 存储桶信息
     */
    BucketVO createBucket(BucketCreateRequest bucketCreateRequest, int userId);
    
    /**
     * 获取用户的所有存储桶
     *
     * @param userId 用户ID
     * @return 存储桶列表
     */
    List<BucketVO> listMyBuckets(int userId);
    
    /**
     * 检查存储桶是否存在且属于当前用户
     *
     * @param bucketId 存储桶ID
     * @param userId 用户ID
     * @return 存储桶信息
     */
    Bucket checkBucketPermission(Integer bucketId, int userId);
}