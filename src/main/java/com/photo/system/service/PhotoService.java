package com.photo.system.service;

import com.photo.system.dto.FileListResponse;
import com.photo.system.dto.UploadResponse;
import com.photo.system.util.FileNameGenerator;
import com.photo.system.validator.FileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 照片业务服务
 * 负责照片上传下载的业务逻辑处理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoService {
    
    private final FileValidator fileValidator;
    private final FileStorageService fileStorageService;
    private final FileNameGenerator fileNameGenerator;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 上传单个照片
     * 
     * @param file 上传的文件
     * @return 上传响应数据
     */
    public UploadResponse uploadPhoto(MultipartFile file) {
        log.info("开始上传照片: {}", file.getOriginalFilename());
        
        // 1. 验证文件
        fileValidator.validateFile(file);
        
        // 2. 生成存储文件名
        String storedFileName = fileNameGenerator.generateFileName(file.getOriginalFilename());
        
        // 3. 存储文件
        String relativePath = fileStorageService.storeFile(file, storedFileName);
        
        // 4. 构建响应
        LocalDateTime uploadTime = LocalDateTime.now();
        
        return UploadResponse.builder()
                .fileName(file.getOriginalFilename())
                .storedFileName(relativePath)
                .fileSize(file.getSize())
                .uploadTime(uploadTime)
                .downloadUrl("/api/photos/" + relativePath)
                .previewUrl("/api/photos/preview/" + relativePath)
                .build();
    }
    
    /**
     * 批量上传照片
     * 
     * @param files 上传的文件数组
     * @return 上传响应列表
     */
    public List<UploadResponse> uploadPhotos(MultipartFile[] files) {
        log.info("开始批量上传照片,共{}个文件", files.length);
        
        // 验证所有文件
        fileValidator.validateFiles(files);
        
        List<UploadResponse> responses = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                UploadResponse response = uploadPhoto(file);
                responses.add(response);
            } catch (Exception e) {
                log.error("上传文件失败: {}", file.getOriginalFilename(), e);
                // 可以选择继续上传其他文件,或者抛出异常
                throw e;
            }
        }
        
        log.info("批量上传完成,成功{}个", responses.size());
        return responses;
    }
    
    /**
     * 下载照片
     * 
     * @param fileName 文件名
     * @return 文件资源
     */
    public Resource downloadPhoto(String fileName) {
        log.info("下载照片: {}", fileName);
        return fileStorageService.loadFileAsResource(fileName);
    }
    
    /**
     * 预览照片
     * 
     * @param fileName 文件名
     * @return 文件资源
     */
    public Resource previewPhoto(String fileName) {
        log.info("预览照片: {}", fileName);
        return fileStorageService.loadFileAsResource(fileName);
    }
    
    /**
     * 删除照片
     * 
     * @param fileName 文件名
     * @return 是否删除成功
     */
    public boolean deletePhoto(String fileName) {
        log.info("删除照片: {}", fileName);
        return fileStorageService.deleteFile(fileName);
    }
    
    /**
     * 获取照片列表
     * 
     * @param page 页码(从1开始)
     * @param size 每页数量
     * @return 照片列表响应
     */
    public FileListResponse getPhotoList(int page, int size) {
        log.info("获取照片列表: page={}, size={}", page, size);
        
        // 获取所有文件
        List<String> allFiles = fileStorageService.listAllFiles();
        
        // 按修改时间倒序排序
        allFiles.sort(Comparator.reverseOrder());
        
        // 分页处理
        int total = allFiles.size();
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, total);
        
        List<String> pageFiles = startIndex < total ? 
            allFiles.subList(startIndex, endIndex) : new ArrayList<>();
        
        // 构建文件信息列表
        List<FileListResponse.FileInfo> fileInfoList = new ArrayList<>();
        
        for (String fileName : pageFiles) {
            try {
                long fileSize = fileStorageService.getFileSize(fileName);
                String uploadTime = getFileCreationTime(fileName);
                
                FileListResponse.FileInfo fileInfo = FileListResponse.FileInfo.builder()
                        .fileName(fileName)
                        .fileSize(fileSize)
                        .uploadTime(uploadTime)
                        .downloadUrl("/api/photos/" + fileName)
                        .previewUrl("/api/photos/preview/" + fileName)
                        .build();
                
                fileInfoList.add(fileInfo);
                
            } catch (Exception e) {
                log.warn("获取文件信息失败: {}", fileName, e);
            }
        }
        
        return FileListResponse.builder()
                .files(fileInfoList)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }
    
    /**
     * 获取文件创建时间
     */
    private String getFileCreationTime(String fileName) {
        try {
            Path filePath = Paths.get(fileStorageService.getClass()
                .getDeclaredField("uploadPath")
                .get(fileStorageService).toString())
                .resolve(fileName);
            
            BasicFileAttributes attrs = Files.readAttributes(filePath, BasicFileAttributes.class);
            LocalDateTime creationTime = LocalDateTime.ofInstant(
                attrs.creationTime().toInstant(), 
                ZoneId.systemDefault()
            );
            
            return creationTime.format(DATE_TIME_FORMATTER);
            
        } catch (Exception e) {
            log.warn("获取文件创建时间失败: {}", fileName);
            return LocalDateTime.now().format(DATE_TIME_FORMATTER);
        }
    }
    
    /**
     * 获取文件MIME类型
     */
    public String getContentType(String fileName) {
        String extension = fileNameGenerator.getFileExtension(fileName);
        
        return switch (extension.toLowerCase()) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }
}
