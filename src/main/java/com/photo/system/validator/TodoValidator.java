package com.photo.system.validator;

import com.photo.system.dto.TodoRequest;
import com.photo.system.exception.InvalidTodoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Todo 验证器
 */
@Slf4j
@Component
public class TodoValidator {
    
    @Value("${todo.max-title-length:100}")
    private int maxTitleLength;
    
    @Value("${todo.max-description-length:500}")
    private int maxDescriptionLength;
    
    /**
     * 验证创建待办请求
     */
    public void validateCreateRequest(TodoRequest request) {
        validateTitle(request.getTitle(), true);
        validateDescription(request.getDescription());
    }
    
    /**
     * 验证更新待办请求
     */
    public void validateUpdateRequest(TodoRequest request) {
        // 更新时标题可以为空（表示不更新）
        if (request.getTitle() != null) {
            validateTitle(request.getTitle(), false);
        }
        validateDescription(request.getDescription());
    }
    
    /**
     * 验证标题
     */
    private void validateTitle(String title, boolean required) {
        if (title == null || title.trim().isEmpty()) {
            if (required) {
                throw new InvalidTodoException("待办标题不能为空");
            }
            return;
        }
        
        String trimmedTitle = title.trim();
        if (trimmedTitle.length() > maxTitleLength) {
            throw new InvalidTodoException("待办标题长度不能超过 " + maxTitleLength + " 字符");
        }
    }
    
    /**
     * 验证描述
     */
    private void validateDescription(String description) {
        if (description != null && description.length() > maxDescriptionLength) {
            throw new InvalidTodoException("待办描述长度不能超过 " + maxDescriptionLength + " 字符");
        }
    }
    
    /**
     * 验证分页参数
     */
    public void validatePageParams(int page, int size, int maxPageSize) {
        if (page < 0) {
            throw new InvalidTodoException("页码必须大于等于 0");
        }
        
        if (size < 1) {
            throw new InvalidTodoException("每页大小必须大于 0");
        }
        
        if (size > maxPageSize) {
            throw new InvalidTodoException("每页大小不能超过 " + maxPageSize);
        }
    }
}
