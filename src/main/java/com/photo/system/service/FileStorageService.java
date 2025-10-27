package com.photo.system.service;

import com.photo.system.config.FileStorageConfig;
import com.photo.system.exception.FileNotFoundException;
import com.photo.system.exception.FileStorageException;
import com.photo.system.exception.StorageFullException;
import com.photo.system.util.FileNameGenerator;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 文件存储服务
 * 负责文件的物理存储和检索
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {
    
    private final FileStorageConfig fileStorageConfig;
    private final FileNameGenerator fileNameGenerator;
    
    private Path uploadPath;
    
    /**
     * 初始化存储目录
     */
    @PostConstruct
    public void init() {
        try {
            uploadPath = Paths.get(fileStorageConfig.getPath()).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            log.info("文件存储目录初始化成功: {}", uploadPath);
        } catch (IOException e) {
            log.error("无法创建上传目录: {}", e.getMessage(), e);
            throw new FileStorageException("无法创建上传目录", e);
        }
    }
    
    /**
     * 存储文件
     * 
     * @param file 上传的文件
     * @param storedFileName 存储的文件名
     * @return 存储的相对路径
     */
    public String storeFile(MultipartFile file, String storedFileName) {
        try {
            // 检查存储空间
            checkStorageSpace();
            
            // 获取日期分组路径
            String datePath = fileNameGenerator.getDateBasedPath();
            Path dateDirectory = uploadPath.resolve(datePath);
            Files.createDirectories(dateDirectory);
            
            // 目标文件路径
            Path targetLocation = dateDirectory.resolve(storedFileName);
            
            // 确保路径安全
            if (!targetLocation.normalize().startsWith(uploadPath)) {
                throw new FileStorageException("文件存储路径不安全");
            }
            
            // 复制文件
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
            
            String relativePath = datePath + "/" + storedFileName;
            log.info("文件存储成功: {} -> {}", file.getOriginalFilename(), relativePath);
            
            return relativePath;
            
        } catch (IOException e) {
            log.error("文件存储失败: {}", e.getMessage(), e);
            throw new FileStorageException("文件存储失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 加载文件资源
     * 
     * @param fileName 文件名(可能包含路径)
     * @return 文件资源
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            // 规范化文件名,防止路径遍历
            fileName = normalizeFileName(fileName);
            
            Path filePath = uploadPath.resolve(fileName).normalize();
            
            // 确保文件路径在上传目录内
            if (!filePath.startsWith(uploadPath)) {
                throw new FileStorageException("文件路径不安全");
            }
            
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                log.debug("文件加载成功: {}", fileName);
                return resource;
            } else {
                log.warn("文件不存在或不可读: {}", fileName);
                throw new FileNotFoundException("文件不存在: " + fileName, fileName);
            }
            
        } catch (IOException e) {
            log.error("文件加载失败: {}", e.getMessage(), e);
            throw new FileNotFoundException("文件加载失败: " + fileName, fileName);
        }
    }
    
    /**
     * 删除文件
     * 
     * @param fileName 文件名(可能包含路径)
     * @return 是否删除成功
     */
    public boolean deleteFile(String fileName) {
        try {
            fileName = normalizeFileName(fileName);
            Path filePath = uploadPath.resolve(fileName).normalize();
            
            if (!filePath.startsWith(uploadPath)) {
                throw new FileStorageException("文件路径不安全");
            }
            
            boolean deleted = Files.deleteIfExists(filePath);
            
            if (deleted) {
                log.info("文件删除成功: {}", fileName);
            } else {
                log.warn("文件不存在,无需删除: {}", fileName);
            }
            
            return deleted;
            
        } catch (IOException e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            throw new FileStorageException("文件删除失败: " + fileName, e);
        }
    }
    
    /**
     * 列出所有文件
     * 
     * @return 文件名列表
     */
    public List<String> listAllFiles() {
        try {
            List<String> files = new ArrayList<>();
            
            if (!Files.exists(uploadPath)) {
                return files;
            }
            
            try (Stream<Path> paths = Files.walk(uploadPath)) {
                paths.filter(Files::isRegularFile)
                     .forEach(path -> {
                         String relativePath = uploadPath.relativize(path).toString();
                         // 统一使用正斜杠
                         relativePath = relativePath.replace("\\", "/");
                         files.add(relativePath);
                     });
            }
            
            log.debug("列出文件成功,共{}个文件", files.size());
            return files;
            
        } catch (IOException e) {
            log.error("列出文件失败: {}", e.getMessage(), e);
            throw new FileStorageException("列出文件失败", e);
        }
    }
    
    /**
     * 获取文件信息
     * 
     * @param fileName 文件名
     * @return 文件大小
     */
    public long getFileSize(String fileName) {
        try {
            fileName = normalizeFileName(fileName);
            Path filePath = uploadPath.resolve(fileName).normalize();
            
            if (!filePath.startsWith(uploadPath)) {
                throw new FileStorageException("文件路径不安全");
            }
            
            return Files.size(filePath);
            
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", e.getMessage(), e);
            throw new FileStorageException("获取文件信息失败", e);
        }
    }
    
    /**
     * 检查存储空间
     */
    private void checkStorageSpace() {
        try {
            long usableSpace = Files.getFileStore(uploadPath).getUsableSpace();
            long minRequiredSpace = 100 * 1024 * 1024; // 100MB
            
            if (usableSpace < minRequiredSpace) {
                log.error("存储空间不足: 可用空间{}MB", usableSpace / 1024 / 1024);
                throw new StorageFullException("存储空间不足", usableSpace);
            }
            
        } catch (IOException e) {
            log.warn("无法检查存储空间: {}", e.getMessage());
        }
    }
    
    /**
     * 规范化文件名
     */
    private String normalizeFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        // 移除开头的斜杠
        fileName = fileName.replaceFirst("^/+", "");
        
        // 检查路径遍历
        if (fileName.contains("..")) {
            throw new FileStorageException("文件名包含非法字符");
        }
        
        return fileName;
    }
}

