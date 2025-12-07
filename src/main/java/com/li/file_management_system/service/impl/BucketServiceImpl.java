package com.li.file_management_system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.li.file_management_system.common.ErrorCode;
import com.li.file_management_system.exception.BusinessException;
import com.li.file_management_system.exception.ThrowUtils;
import com.li.file_management_system.mapper.BucketMapper;
import com.li.file_management_system.model.dto.BucketCreateRequest;
import com.li.file_management_system.model.entity.Bucket;
import com.li.file_management_system.model.vo.BucketVO;
import com.li.file_management_system.service.BucketService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author Asus
* @description 针对表【bucket】的数据库操作Service实现
* @createDate 2025-12-07 12:15:53
*/
@Service
public class BucketServiceImpl extends ServiceImpl<BucketMapper, Bucket>
    implements BucketService{

    @Override
    public BucketVO createBucket(BucketCreateRequest bucketCreateRequest, int userId) {
        // 参数校验
        if (bucketCreateRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        
        String name = bucketCreateRequest.getName();
        ThrowUtils.throwIf(name == null || name.isEmpty(), ErrorCode.PARAMS_ERROR, "存储桶名称不能为空");
        
        // 检查该用户是否已有同名存储桶
        QueryWrapper<Bucket> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("name", name);
        Bucket existBucket = this.getOne(queryWrapper);
        ThrowUtils.throwIf(existBucket != null, ErrorCode.PARAMS_ERROR, "该存储桶名称已存在");
        
        // 创建存储桶
        Bucket bucket = new Bucket();
        bucket.setUserId(userId);
        bucket.setName(name);
        
        boolean saveResult = this.save(bucket);
        ThrowUtils.throwIf(!saveResult, ErrorCode.OPERATION_ERROR, "创建存储桶失败");
        
        // 转换为BucketVO
        BucketVO bucketVO = new BucketVO();
        BeanUtils.copyProperties(bucket, bucketVO);
        return bucketVO;
    }

    @Override
    public List<BucketVO> listMyBuckets(int userId) {
        // 查询该用户的所有存储桶
        QueryWrapper<Bucket> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        List<Bucket> bucketList = this.list(queryWrapper);
        
        // 转换为BucketVO列表
        List<BucketVO> bucketVOList = new ArrayList<>();
        for (Bucket bucket : bucketList) {
            BucketVO bucketVO = new BucketVO();
            BeanUtils.copyProperties(bucket, bucketVO);
            bucketVOList.add(bucketVO);
        }
        
        return bucketVOList;
    }
    
    @Override
    public Bucket checkBucketPermission(Integer bucketId, int userId) {
        // 参数校验
        ThrowUtils.throwIf(bucketId == null, ErrorCode.PARAMS_ERROR, "存储桶ID不能为空");
        
        // 检查存储桶是否存在且属于当前用户
        Bucket bucket = this.getById(bucketId);
        ThrowUtils.throwIf(bucket == null, ErrorCode.NOT_FOUND_ERROR, "存储桶不存在");
        ThrowUtils.throwIf(!bucket.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR, "无权限访问该存储桶");
        
        return bucket;
    }
}