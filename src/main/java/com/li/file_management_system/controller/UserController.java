package com.li.file_management_system.controller;

import com.li.file_management_system.common.BaseResponse;
import com.li.file_management_system.common.ResultUtils;
import com.li.file_management_system.model.dto.UserRegisterRequest;
import com.li.file_management_system.model.dto.UserLoginRequest;
import com.li.file_management_system.model.dto.VerifyCodeRequest;
import com.li.file_management_system.model.vo.UserVO;
import com.li.file_management_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 发送注册验证码邮件
     *
     * @param userRegisterRequest 邮箱注册请求参数
     * @return 发送结果
     */
    @PostMapping("/send-register-code")
    public BaseResponse<Boolean> sendRegisterCode(@RequestBody UserRegisterRequest userRegisterRequest) {
        boolean result = userService.sendRegisterCode(userRegisterRequest);
        return ResultUtils.success(result);
    }

    /**
     * 验证注册验证码并完成注册
     *
     * @param verifyCodeRequest 验证码请求参数
     * @return 用户信息
     */
    @PostMapping("/verify-and-register")
    public BaseResponse<UserVO> verifyAndRegister(@RequestBody VerifyCodeRequest verifyCodeRequest) {
        UserVO userVO = userService.verifyAndRegister(verifyCodeRequest);
        return ResultUtils.success(userVO);
    }

    /**
     * 用户登录
     *
     * @param userLoginRequest 用户登录请求参数
     * @return token
     */
    @PostMapping("/login")
    public BaseResponse<String> login(@RequestBody UserLoginRequest userLoginRequest) {
        String token = userService.userLogin(userLoginRequest);
        return ResultUtils.success(token);
    }
}