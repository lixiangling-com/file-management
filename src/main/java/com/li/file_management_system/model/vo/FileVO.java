package com.li.file_management_system.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文件视图对象
 */
@Data
public class FileVO implements Serializable {
    
    /**
     * id
     */
    private Integer id;

    /**
     * 文件前缀
     */
    private String prefix;

    /**
     * 文件名
     */
    private String name;

    /**
     * 文件大小
     */
    private Long size;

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