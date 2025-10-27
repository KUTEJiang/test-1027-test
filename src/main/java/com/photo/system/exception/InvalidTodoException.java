package com.photo.system.exception;

/**
 * 无效 Todo 异常
 */
public class InvalidTodoException extends RuntimeException {
    
    public InvalidTodoException(String message) {
        super(message);
    }
}
