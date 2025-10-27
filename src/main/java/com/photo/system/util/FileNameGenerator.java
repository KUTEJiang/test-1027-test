package com.photo.system.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件名生成器
 * 生成规则: UUID + 时间戳 + 原始扩展名
 */
@Component
public class FileNameGenerator {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    /**
     * 生成唯一文件名
     * 
     * @param originalFileName 原始文件名
     * @return 唯一文件名
     */
    public String generateFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String uuid = UUID.randomUUID().toString();
        String timestamp = LocalDateTime.now().format(FORMATTER);
        
        return uuid + "_" + timestamp + (extension.isEmpty() ? "" : "." + extension);
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param fileName 文件名
     * @return 扩展名(不含点号)
     */
    public String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * 获取按日期分组的存储路径
     * 格式: yyyy/MM/dd
     * 
     * @return 日期路径
     */
    public String getDateBasedPath() {
        LocalDateTime now = LocalDateTime.now();
        return String.format("%04d/%02d/%02d", 
            now.getYear(), 
            now.getMonthValue(), 
            now.getDayOfMonth());
    }
}
