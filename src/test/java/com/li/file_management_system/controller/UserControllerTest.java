package com.li.file_management_system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.file_management_system.model.dto.UserRegisterRequest;
import com.li.file_management_system.model.dto.UserLoginRequest;
import com.li.file_management_system.model.dto.VerifyCodeRequest;
import com.li.file_management_system.model.vo.UserVO;
import com.li.file_management_system.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSendRegisterCode_Success() throws Exception {
        // 准备测试数据
        UserRegisterRequest registerRequest = new UserRegisterRequest();
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setUsername("newuser");
        registerRequest.setPassword("password123");

        // 配置mock行为
        when(userService.sendRegisterCode(any(UserRegisterRequest.class))).thenReturn(true);

        // 执行测试
        mockMvc.perform(post("/api/user/send-register-code")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        // 验证调用
        verify(userService, times(1)).sendRegisterCode(any(UserRegisterRequest.class));
    }

    @Test
    void testVerifyAndRegister_Success() throws Exception {
        // 准备测试数据
        VerifyCodeRequest verifyRequest = new VerifyCodeRequest();
        verifyRequest.setEmail("newuser@example.com");
        verifyRequest.setCode("123456");
        
        UserVO userVO = new UserVO();
        userVO.setEmail("newuser@example.com");
        userVO.setUsername("newuser");

        // 配置mock行为
        when(userService.verifyAndRegister(any(VerifyCodeRequest.class))).thenReturn(userVO);

        // 执行测试
        mockMvc.perform(post("/api/user/verify-and-register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(verifyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(userService, times(1)).verifyAndRegister(any(VerifyCodeRequest.class));
    }

    @Test
    void testLogin_Success() throws Exception {
        // 准备测试数据
        UserLoginRequest loginRequest = new UserLoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        // 配置mock行为
        when(userService.userLogin(any(UserLoginRequest.class))).thenReturn("test-token");

        // 执行测试
        mockMvc.perform(post("/api/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(userService, times(1)).userLogin(any(UserLoginRequest.class));
    }
}