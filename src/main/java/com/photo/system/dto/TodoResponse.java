package com.photo.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Todo 响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoResponse {
    
    /**
     * 待办事项 ID
     */
    private Long id;
    
    /**
     * 待办标题
     */
    private String title;
    
    /**
     * 待办描述
     */
    private String description;
    
    /**
     * 完成状态
     */
    private Boolean completed;
    
    /**
     * 创建时间（ISO 8601 格式）
     */
    private String createdTime;
    
    /**
     * 更新时间（ISO 8601 格式）
     */
    private String updatedTime;
}
