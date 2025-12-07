package com.li.file_management_system.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.li.file_management_system.model.entity.Bucket;
import com.li.file_management_system.model.entity.File;
import com.li.file_management_system.model.vo.FileVO;
import com.li.file_management_system.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileService fileService;

    private Bucket testBucket;
    private File testFile;
    private FileVO testFileVO;

    @BeforeEach
    void setUp() {
        testBucket = new Bucket();
        testBucket.setId(1);
        testBucket.setUserId(1);
        testBucket.setName("test-bucket");

        testFile = new File();
        testFile.setId(1);
        testFile.setBucketId(1);
        testFile.setName("test.txt");
        testFile.setPrefix("");
        testFile.setSize(1024L);
        
        testFileVO = new FileVO();
        testFileVO.setId(1);
        testFileVO.setName("test.txt");
        testFileVO.setPrefix("");
        testFileVO.setSize(1024L);
    }

    @Test
    void testUploadFile_Success() throws Exception {
        // 准备测试数据
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "test.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "Hello, World!".getBytes()
        );

        // 配置mock行为
        when(fileService.uploadFile(anyInt(), anyString(), any(), anyInt())).thenReturn(testFileVO);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.multipart("/api/file/upload")
                .file(mockFile)
                .param("bucketId", "1")
                .param("prefix", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("test.txt"));

        // 验证调用
        verify(fileService, times(1)).uploadFile(anyInt(), anyString(), any(), anyInt());

        // 清理登录状态
        StpUtil.logout();
    }

    @Test
    void testListFiles_Success() throws Exception {
        // 准备测试数据
        List<FileVO> fileVOList = Arrays.asList(testFileVO);

        // 配置mock行为
        when(fileService.listFiles(anyInt(), anyString(), anyInt())).thenReturn(fileVOList);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(get("/api/file/list")
                .param("bucketId", "1")
                .param("prefix", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("test.txt"));

        // 验证调用
        verify(fileService, times(1)).listFiles(anyInt(), anyString(), anyInt());

        // 清理登录状态
        StpUtil.logout();
    }
    
    @Test
    void testDownloadFile_Success() throws Exception {
        // 准备测试数据
        byte[] fileContent = "Hello, World!".getBytes();

        // 配置mock行为
        when(fileService.downloadFile(anyInt(), anyInt())).thenReturn(fileContent);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(get("/api/file/download/1"))
                .andExpect(status().isOk());

        // 验证调用
        verify(fileService, times(1)).downloadFile(anyInt(), anyInt());

        // 清理登录状态
        StpUtil.logout();
    }
    
    @Test
    void testDeleteFile_Success() throws Exception {
        // 配置mock行为
        when(fileService.deleteFile(anyInt(), anyInt())).thenReturn(true);

        // 登录用户
        StpUtil.login(1);

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/file/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        // 验证调用
        verify(fileService, times(1)).deleteFile(anyInt(), anyInt());

        // 清理登录状态
        StpUtil.logout();
    }
}