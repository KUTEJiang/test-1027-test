package com.photo.system.exception;

import lombok.Getter;

/**
 * 无效文件异常
 */
@Getter
public class InvalidFileException extends RuntimeException {
    
    private final String fileName;
    
    public InvalidFileException(String message) {
        super(message);
        this.fileName = null;
    }
    
    public InvalidFileException(String message, String fileName) {
        super(message);
        this.fileName = fileName;
    }
}
