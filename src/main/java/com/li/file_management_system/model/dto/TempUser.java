package com.li.file_management_system.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 临时用户信息
 */
@Data
public class TempUser implements Serializable {
    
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
    
    public TempUser() {}
    
    public TempUser(String email, String username, String password) {
        this.email = email;
        this.username = username;
        this.password = password;
    }
    
    private static final long serialVersionUID = 1L;
}