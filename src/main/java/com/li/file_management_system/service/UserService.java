package com.li.file_management_system.service;

import com.li.file_management_system.model.dto.UserRegisterRequest;
import com.li.file_management_system.model.dto.UserLoginRequest;
import com.li.file_management_system.model.dto.VerifyCodeRequest;
import com.li.file_management_system.model.entity.User;
import com.li.file_management_system.model.vo.UserVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author Asus
* @description 针对表【user】的数据库操作Service
* @createDate 2025-12-07 12:16:12
*/
public interface UserService extends IService<User> {
    
    /**
     * 发送注册验证码
     *
     * @param userRegisterRequest 用户注册请求参数
     * @return 是否发送成功
     */
    boolean sendRegisterCode(UserRegisterRequest userRegisterRequest);
    
    /**
     * 验证注册验证码并完成注册
     *
     * @param verifyCodeRequest 验证码请求参数
     * @return 用户信息
     */
    UserVO verifyAndRegister(VerifyCodeRequest verifyCodeRequest);
    
    /**
     * 用户登录
     *
     * @param userLoginRequest 用户登录请求参数
     * @return token
     */
    String userLogin(UserLoginRequest userLoginRequest);
}