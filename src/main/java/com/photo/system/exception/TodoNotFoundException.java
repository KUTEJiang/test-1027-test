package com.photo.system.exception;

/**
 * Todo 未找到异常
 */
public class TodoNotFoundException extends RuntimeException {
    
    public TodoNotFoundException(String message) {
        super(message);
    }
    
    public TodoNotFoundException(Long id) {
        super("未找到ID为 " + id + " 的待办事项");
    }
}
