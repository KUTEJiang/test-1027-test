package com.photo.system.exception;

import lombok.Getter;

/**
 * 文件未找到异常
 */
@Getter
public class FileNotFoundException extends RuntimeException {
    
    private final String fileName;
    
    public FileNotFoundException(String message) {
        super(message);
        this.fileName = null;
    }
    
    public FileNotFoundException(String message, String fileName) {
        super(message);
        this.fileName = fileName;
    }
}
