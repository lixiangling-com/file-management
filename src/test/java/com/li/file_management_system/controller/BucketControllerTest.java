package com.li.file_management_system.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.li.file_management_system.model.dto.BucketCreateRequest;
import com.li.file_management_system.model.entity.Bucket;
import com.li.file_management_system.model.vo.BucketVO;
import com.li.file_management_system.service.BucketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BucketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BucketService bucketService;

    @Autowired
    private ObjectMapper objectMapper;

    private Bucket testBucket;
    private BucketVO testBucketVO;

    @BeforeEach
    void setUp() {
        testBucket = new Bucket();
        testBucket.setId(1);
        testBucket.setUserId(1);
        testBucket.setName("test-bucket");
        
        testBucketVO = new BucketVO();
        testBucketVO.setId(1);
        testBucketVO.setName("test-bucket");
    }

    @Test
    void testCreateBucket_Success() throws Exception {
        // 准备测试数据
        BucketCreateRequest createRequest = new BucketCreateRequest();
        createRequest.setName("new-bucket");

        // 配置mock行为
        when(bucketService.createBucket(any(BucketCreateRequest.class), anyInt())).thenReturn(testBucketVO);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(post("/api/bucket/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("test-bucket"));

        // 验证调用
        verify(bucketService, times(1)).createBucket(any(BucketCreateRequest.class), anyInt());
        
        // 清理登录状态
        StpUtil.logout();
    }

    @Test
    void testListMyBuckets_Success() throws Exception {
        // 准备测试数据
        List<BucketVO> bucketVOList = Arrays.asList(testBucketVO);
        
        // 配置mock行为
        when(bucketService.listMyBuckets(anyInt())).thenReturn(bucketVOList);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(get("/api/bucket/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("test-bucket"));

        // 验证调用
        verify(bucketService, times(1)).listMyBuckets(anyInt());
        
        // 清理登录状态
        StpUtil.logout();
    }
}