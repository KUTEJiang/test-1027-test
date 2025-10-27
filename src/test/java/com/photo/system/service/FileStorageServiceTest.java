package com.photo.system.service;

import com.photo.system.config.FileStorageConfig;
import com.photo.system.exception.FileNotFoundException;
import com.photo.system.exception.FileStorageException;
import com.photo.system.util.FileNameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FileStorageService测试
 */
class FileStorageServiceTest {
    
    @TempDir
    Path tempDir;
    
    private FileStorageService fileStorageService;
    private FileNameGenerator fileNameGenerator;
    
    @BeforeEach
    void setUp() {
        FileStorageConfig config = new FileStorageConfig();
        config.setPath(tempDir.toString());
        
        fileNameGenerator = new FileNameGenerator();
        fileStorageService = new FileStorageService(config, fileNameGenerator);
        fileStorageService.init();
    }
    
    @Test
    void testStoreFile() {
        // 准备测试数据
        byte[] content = "test image content".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            content
        );
        
        String storedFileName = "test-file.jpg";
        
        // 执行
        String relativePath = fileStorageService.storeFile(file, storedFileName);
        
        // 验证
        assertNotNull(relativePath);
        assertTrue(relativePath.contains("test-file.jpg"));
    }
    
    @Test
    void testLoadFileAsResource() {
        // 准备:先存储一个文件
        byte[] content = "test content".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            content
        );
        
        String storedFileName = "test-load.jpg";
        String relativePath = fileStorageService.storeFile(file, storedFileName);
        
        // 执行
        Resource resource = fileStorageService.loadFileAsResource(relativePath);
        
        // 验证
        assertNotNull(resource);
        assertTrue(resource.exists());
        assertTrue(resource.isReadable());
    }
    
    @Test
    void testLoadNonExistentFile() {
        // 验证加载不存在的文件会抛出异常
        assertThrows(FileNotFoundException.class, () -> {
            fileStorageService.loadFileAsResource("non-existent.jpg");
        });
    }
    
    @Test
    void testDeleteFile() {
        // 准备:先存储一个文件
        byte[] content = "test content".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            content
        );
        
        String storedFileName = "test-delete.jpg";
        String relativePath = fileStorageService.storeFile(file, storedFileName);
        
        // 执行
        boolean deleted = fileStorageService.deleteFile(relativePath);
        
        // 验证
        assertTrue(deleted);
        
        // 再次删除应该返回false
        boolean deletedAgain = fileStorageService.deleteFile(relativePath);
        assertFalse(deletedAgain);
    }
    
    @Test
    void testListAllFiles() {
        // 准备:存储多个文件
        for (int i = 0; i < 3; i++) {
            byte[] content = ("test content " + i).getBytes();
            MockMultipartFile file = new MockMultipartFile(
                "file", 
                "test" + i + ".jpg", 
                "image/jpeg", 
                content
            );
            
            fileStorageService.storeFile(file, "test-" + i + ".jpg");
        }
        
        // 执行
        List<String> files = fileStorageService.listAllFiles();
        
        // 验证
        assertNotNull(files);
        assertEquals(3, files.size());
    }
    
    @Test
    void testGetFileSize() {
        // 准备:存储一个文件
        byte[] content = "test content with known size".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            content
        );
        
        String storedFileName = "test-size.jpg";
        String relativePath = fileStorageService.storeFile(file, storedFileName);
        
        // 执行
        long fileSize = fileStorageService.getFileSize(relativePath);
        
        // 验证
        assertEquals(content.length, fileSize);
    }
    
    @Test
    void testPathTraversalPrevention() {
        // 验证路径遍历攻击防护
        assertThrows(FileStorageException.class, () -> {
            fileStorageService.loadFileAsResource("../../../etc/passwd");
        });
    }
}
