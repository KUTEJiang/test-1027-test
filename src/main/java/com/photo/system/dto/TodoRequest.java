package com.photo.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

/**
 * Todo 请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoRequest {
    
    /**
     * 待办标题
     */
    @Size(min = 1, max = 100, message = "标题长度必须在1-100字符之间")
    private String title;
    
    /**
     * 待办描述
     */
    @Size(max = 500, message = "描述长度不能超过500字符")
    private String description;
    
    /**
     * 完成状态（用于更新）
     */
    private Boolean completed;
}
