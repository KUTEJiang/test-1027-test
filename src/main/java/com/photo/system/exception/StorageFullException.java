package com.photo.system.exception;

import lombok.Getter;

/**
 * 存储空间不足异常
 */
@Getter
public class StorageFullException extends RuntimeException {
    
    private final Long availableSpace;
    
    public StorageFullException(String message, Long availableSpace) {
        super(message);
        this.availableSpace = availableSpace;
    }
}
