package com.photo.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Todo 分页列表响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoListResponse {
    
    /**
     * 待办事项列表
     */
    private List<TodoResponse> content;
    
    /**
     * 总记录数
     */
    private Long totalElements;
    
    /**
     * 总页数
     */
    private Integer totalPages;
    
    /**
     * 当前页码
     */
    private Integer currentPage;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
}
