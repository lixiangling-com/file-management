package com.li.file_management_system.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 存储桶创建请求参数
 */
@Data
public class BucketCreateRequest implements Serializable {
    
    /**
     * 存储桶名称
     */
    private String name;
    
    private static final long serialVersionUID = 1L;
}