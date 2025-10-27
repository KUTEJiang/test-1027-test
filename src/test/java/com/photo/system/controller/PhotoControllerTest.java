package com.photo.system.controller;

import com.photo.system.dto.FileListResponse;
import com.photo.system.dto.UploadResponse;
import com.photo.system.service.PhotoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PhotoController集成测试
 */
@WebMvcTest(PhotoController.class)
class PhotoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private PhotoService photoService;
    
    @Test
    void testUploadPhoto() throws Exception {
        // 准备测试数据
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        UploadResponse uploadResponse = UploadResponse.builder()
            .fileName("test.jpg")
            .storedFileName("uuid-123.jpg")
            .fileSize(100L)
            .uploadTime(LocalDateTime.now())
            .downloadUrl("/api/photos/uuid-123.jpg")
            .previewUrl("/api/photos/preview/uuid-123.jpg")
            .build();
        
        when(photoService.uploadPhoto(any())).thenReturn(uploadResponse);
        
        // 执行并验证
        mockMvc.perform(multipart("/api/photos/upload")
                .file(file))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("文件上传成功"))
            .andExpect(jsonPath("$.data.fileName").value("test.jpg"));
    }
    
    @Test
    void testUploadMultiplePhotos() throws Exception {
        // 准备测试数据
        MockMultipartFile file1 = new MockMultipartFile(
            "files",
            "test1.jpg",
            "image/jpeg",
            "test1".getBytes()
        );
        
        MockMultipartFile file2 = new MockMultipartFile(
            "files",
            "test2.jpg",
            "image/jpeg",
            "test2".getBytes()
        );
        
        List<UploadResponse> responses = List.of(
            UploadResponse.builder()
                .fileName("test1.jpg")
                .storedFileName("uuid-1.jpg")
                .fileSize(5L)
                .uploadTime(LocalDateTime.now())
                .downloadUrl("/api/photos/uuid-1.jpg")
                .previewUrl("/api/photos/preview/uuid-1.jpg")
                .build(),
            UploadResponse.builder()
                .fileName("test2.jpg")
                .storedFileName("uuid-2.jpg")
                .fileSize(5L)
                .uploadTime(LocalDateTime.now())
                .downloadUrl("/api/photos/uuid-2.jpg")
                .previewUrl("/api/photos/preview/uuid-2.jpg")
                .build()
        );
        
        when(photoService.uploadPhotos(any())).thenReturn(responses);
        
        // 执行并验证
        mockMvc.perform(multipart("/api/photos/upload/batch")
                .file(file1)
                .file(file2))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data.length()").value(2));
    }
    
    @Test
    void testGetPhotoList() throws Exception {
        // 准备测试数据
        FileListResponse response = FileListResponse.builder()
            .files(List.of(
                FileListResponse.FileInfo.builder()
                    .fileName("test.jpg")
                    .fileSize(1024L)
                    .uploadTime("2024-01-15 10:00:00")
                    .downloadUrl("/api/photos/test.jpg")
                    .previewUrl("/api/photos/preview/test.jpg")
                    .build()
            ))
            .total(1)
            .page(1)
            .size(20)
            .build();
        
        when(photoService.getPhotoList(anyInt(), anyInt())).thenReturn(response);
        
        // 执行并验证
        mockMvc.perform(get("/api/photos")
                .param("page", "1")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.total").value(1))
            .andExpect(jsonPath("$.data.files").isArray());
    }
    
    @Test
    void testDeletePhoto() throws Exception {
        when(photoService.deletePhoto(anyString())).thenReturn(true);
        
        // 执行并验证
        mockMvc.perform(delete("/api/photos/test.jpg"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("文件删除成功"));
    }
    
    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/photos/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").value("OK"));
    }
}
