package com.photo.system.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Todo 实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Todo {
    
    /**
     * 待办事项唯一标识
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
     * 创建时间
     */
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;
}
