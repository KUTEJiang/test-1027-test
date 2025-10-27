package com.photo.system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件上传响应数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {
    
    /**
     * 原始文件名
     */
    private String fileName;
    
    /**
     * 存储文件名
     */
    private String storedFileName;
    
    /**
     * 文件大小(字节)
     */
    private Long fileSize;
    
    /**
     * 上传时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;
    
    /**
     * 下载URL
     */
    private String downloadUrl;
    
    /**
     * 预览URL
     */
    private String previewUrl;
}
