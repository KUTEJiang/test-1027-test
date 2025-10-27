package com.photo.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件列表响应数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileListResponse {
    
    /**
     * 文件列表
     */
    private List<FileInfo> files;
    
    /**
     * 总文件数
     */
    private Integer total;
    
    /**
     * 当前页码
     */
    private Integer page;
    
    /**
     * 每页数量
     */
    private Integer size;
    
    /**
     * 文件信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileInfo {
        private String fileName;
        private Long fileSize;
        private String uploadTime;
        private String downloadUrl;
        private String previewUrl;
    }
}
