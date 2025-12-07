package com.li.file_management_system.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户注册请求参数
 */
@Data
public class UserRegisterRequest implements Serializable {
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    private static final long serialVersionUID = 1L;
}