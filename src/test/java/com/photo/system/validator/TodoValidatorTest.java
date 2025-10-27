package com.photo.system.validator;

import com.photo.system.dto.TodoRequest;
import com.photo.system.exception.InvalidTodoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoValidator 测试类
 */
@SpringBootTest
class TodoValidatorTest {
    
    @Autowired
    private TodoValidator todoValidator;
    
    @Test
    void testValidateCreateRequest_Success() {
        TodoRequest request = new TodoRequest();
        request.setTitle("有效标题");
        request.setDescription("有效描述");
        
        // 应该不抛出异常
        assertDoesNotThrow(() -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateCreateRequest_NullTitle_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle(null);
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateCreateRequest_EmptyTitle_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("");
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateCreateRequest_WhitespaceTitle_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("   ");
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateCreateRequest_TitleTooLong_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("a".repeat(101));
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateCreateRequest_DescriptionTooLong_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("有效标题");
        request.setDescription("a".repeat(501));
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateCreateRequest(request);
        });
    }
    
    @Test
    void testValidateUpdateRequest_Success() {
        TodoRequest request = new TodoRequest();
        request.setTitle("新标题");
        request.setDescription("新描述");
        
        assertDoesNotThrow(() -> {
            todoValidator.validateUpdateRequest(request);
        });
    }
    
    @Test
    void testValidateUpdateRequest_NullTitle_Success() {
        // 更新时标题可以为空
        TodoRequest request = new TodoRequest();
        request.setTitle(null);
        request.setDescription("新描述");
        
        assertDoesNotThrow(() -> {
            todoValidator.validateUpdateRequest(request);
        });
    }
    
    @Test
    void testValidateUpdateRequest_TitleTooLong_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("a".repeat(101));
        
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validateUpdateRequest(request);
        });
    }
    
    @Test
    void testValidatePageParams_Success() {
        assertDoesNotThrow(() -> {
            todoValidator.validatePageParams(0, 10, 100);
        });
    }
    
    @Test
    void testValidatePageParams_NegativePage_ThrowsException() {
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validatePageParams(-1, 10, 100);
        });
    }
    
    @Test
    void testValidatePageParams_ZeroSize_ThrowsException() {
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validatePageParams(0, 0, 100);
        });
    }
    
    @Test
    void testValidatePageParams_SizeExceedsMax_ThrowsException() {
        assertThrows(InvalidTodoException.class, () -> {
            todoValidator.validatePageParams(0, 101, 100);
        });
    }
}
