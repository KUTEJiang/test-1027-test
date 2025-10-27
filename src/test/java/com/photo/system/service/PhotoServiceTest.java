package com.photo.system.service;

import com.photo.system.dto.FileListResponse;
import com.photo.system.dto.UploadResponse;
import com.photo.system.exception.InvalidFileException;
import com.photo.system.util.FileNameGenerator;
import com.photo.system.validator.FileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PhotoService测试
 */
@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {
    
    @Mock
    private FileValidator fileValidator;
    
    @Mock
    private FileStorageService fileStorageService;
    
    @Mock
    private FileNameGenerator fileNameGenerator;
    
    @InjectMocks
    private PhotoService photoService;
    
    @BeforeEach
    void setUp() {
        // 初始化mock行为
        when(fileNameGenerator.generateFileName(anyString()))
            .thenReturn("test-uuid-123456.jpg");
        when(fileNameGenerator.getFileExtension(anyString()))
            .thenReturn("jpg");
    }
    
    @Test
    void testUploadPhotoSuccess() {
        // 准备测试数据
        byte[] content = "test image".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "photo.jpg", 
            "image/jpeg", 
            content
        );
        
        when(fileStorageService.storeFile(any(), anyString()))
            .thenReturn("2024/01/15/test-uuid-123456.jpg");
        
        // 执行
        UploadResponse response = photoService.uploadPhoto(file);
        
        // 验证
        assertNotNull(response);
        assertEquals("photo.jpg", response.getFileName());
        assertEquals("2024/01/15/test-uuid-123456.jpg", response.getStoredFileName());
        assertEquals(content.length, response.getFileSize());
        assertNotNull(response.getUploadTime());
        assertNotNull(response.getDownloadUrl());
        assertNotNull(response.getPreviewUrl());
        
        verify(fileValidator, times(1)).validateFile(file);
        verify(fileStorageService, times(1)).storeFile(any(), anyString());
    }
    
    @Test
    void testUploadPhotoWithInvalidFile() {
        // 准备测试数据
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "invalid.txt", 
            "text/plain", 
            "test".getBytes()
        );
        
        // 模拟验证失败
        doThrow(new InvalidFileException("不支持的文件类型"))
            .when(fileValidator).validateFile(file);
        
        // 验证抛出异常
        assertThrows(InvalidFileException.class, () -> {
            photoService.uploadPhoto(file);
        });
        
        verify(fileValidator, times(1)).validateFile(file);
        verify(fileStorageService, never()).storeFile(any(), anyString());
    }
    
    @Test
    void testUploadMultiplePhotos() {
        // 准备测试数据
        MultipartFile[] files = {
            new MockMultipartFile("file1", "photo1.jpg", "image/jpeg", "test1".getBytes()),
            new MockMultipartFile("file2", "photo2.jpg", "image/jpeg", "test2".getBytes())
        };
        
        when(fileStorageService.storeFile(any(), anyString()))
            .thenReturn("2024/01/15/file1.jpg")
            .thenReturn("2024/01/15/file2.jpg");
        
        // 执行
        List<UploadResponse> responses = photoService.uploadPhotos(files);
        
        // 验证
        assertNotNull(responses);
        assertEquals(2, responses.size());
        
        verify(fileValidator, times(1)).validateFiles(files);
        verify(fileStorageService, times(2)).storeFile(any(), anyString());
    }
    
    @Test
    void testDownloadPhoto() {
        // 准备
        Resource mockResource = mock(Resource.class);
        when(fileStorageService.loadFileAsResource(anyString()))
            .thenReturn(mockResource);
        
        // 执行
        Resource resource = photoService.downloadPhoto("test.jpg");
        
        // 验证
        assertNotNull(resource);
        verify(fileStorageService, times(1)).loadFileAsResource("test.jpg");
    }
    
    @Test
    void testDeletePhoto() {
        // 准备
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);
        
        // 执行
        boolean deleted = photoService.deletePhoto("test.jpg");
        
        // 验证
        assertTrue(deleted);
        verify(fileStorageService, times(1)).deleteFile("test.jpg");
    }
    
    @Test
    void testGetPhotoList() {
        // 准备
        when(fileStorageService.listAllFiles())
            .thenReturn(List.of("file1.jpg", "file2.jpg", "file3.jpg"));
        when(fileStorageService.getFileSize(anyString())).thenReturn(1024L);
        
        // 执行
        FileListResponse response = photoService.getPhotoList(1, 10);
        
        // 验证
        assertNotNull(response);
        assertEquals(3, response.getTotal());
        assertEquals(1, response.getPage());
        assertEquals(10, response.getSize());
        assertEquals(3, response.getFiles().size());
    }
    
    @Test
    void testGetContentType() {
        // 测试各种文件类型
        assertEquals("image/jpeg", photoService.getContentType("test.jpg"));
        assertEquals("image/jpeg", photoService.getContentType("test.jpeg"));
        assertEquals("image/png", photoService.getContentType("test.png"));
        assertEquals("image/gif", photoService.getContentType("test.gif"));
        assertEquals("image/bmp", photoService.getContentType("test.bmp"));
        assertEquals("image/webp", photoService.getContentType("test.webp"));
        assertEquals("application/octet-stream", photoService.getContentType("test.unknown"));
    }
}
