package com.li.file_management_system.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户登录请求参数
 */
@Data
public class UserLoginRequest implements Serializable {
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 密码
     */
    private String password;
    
    private static final long serialVersionUID = 1L;
}