package com.photo.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 文件存储配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileStorageConfig {
    
    /**
     * 文件上传路径
     */
    private String path = "./uploads";
    
    /**
     * 最大文件大小(字节)
     */
    private Long maxSize = 10485760L; // 10MB
    
    /**
     * 允许的文件类型
     */
    private String allowedTypes = "jpg,jpeg,png,gif,bmp,webp";
}
