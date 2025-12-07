package com.li.file_management_system.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 存储桶视图对象
 */
@Data
public class BucketVO implements Serializable {
    
    /**
     * id
     */
    private Integer id;

    /**
     * 存储桶名
     */
    private String name;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}