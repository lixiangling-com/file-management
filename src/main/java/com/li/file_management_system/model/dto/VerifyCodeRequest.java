package com.li.file_management_system.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 验证码请求参数
 */
@Data
public class VerifyCodeRequest implements Serializable {
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 验证码
     */
    private String code;
    
    private static final long serialVersionUID = 1L;
}