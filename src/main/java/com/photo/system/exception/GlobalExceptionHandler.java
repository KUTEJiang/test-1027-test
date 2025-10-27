package com.photo.system.exception;

import com.photo.system.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    
    /**
     * 处理文件存储异常
     */
    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ApiResponse<Object>> handleFileStorageException(
            FileStorageException ex, HttpServletRequest request) {
        
        log.error("文件存储异常: {}", ex.getMessage(), ex);
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "STORAGE_ERROR",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * 处理无效文件异常
     */
    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidFileException(
            InvalidFileException ex, HttpServletRequest request) {
        
        log.warn("无效文件异常: {}", ex.getMessage());
        
        String errorCode = determineErrorCode(ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            errorCode,
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * 处理文件未找到异常
     */
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleFileNotFoundException(
            FileNotFoundException ex, HttpServletRequest request) {
        
        log.warn("文件未找到: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "FILE_NOT_FOUND",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * 处理存储空间不足异常
     */
    @ExceptionHandler(StorageFullException.class)
    public ResponseEntity<ApiResponse<Object>> handleStorageFullException(
            StorageFullException ex, HttpServletRequest request) {
        
        log.error("存储空间不足: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "STORAGE_FULL",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INSUFFICIENT_STORAGE).body(response);
    }
    
    /**
     * 处理文件大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Object>> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        
        log.warn("文件大小超限: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            "文件大小超过限制",
            "FILE_TOO_LARGE",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(response);
    }
    
    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        
        log.warn("非法参数: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "INVALID_ARGUMENT",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * 处理待办未找到异常
     */
    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleTodoNotFoundException(
            TodoNotFoundException ex, HttpServletRequest request) {
        
        log.warn("待办未找到: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "TODO_NOT_FOUND",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * 处理无效待办异常
     */
    @ExceptionHandler(InvalidTodoException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidTodoException(
            InvalidTodoException ex, HttpServletRequest request) {
        
        log.warn("无效待办数据: {}", ex.getMessage());
        
        ApiResponse<Object> response = ApiResponse.error(
            ex.getMessage(),
            "INVALID_TODO",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * 处理其他未知异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        log.error("系统异常: {}", ex.getMessage(), ex);
        
        ApiResponse<Object> response = ApiResponse.error(
            "系统内部错误",
            "INTERNAL_ERROR",
            request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * 根据错误信息确定错误代码
     */
    private String determineErrorCode(String message) {
        if (message.contains("为空")) {
            return "FILE_EMPTY";
        } else if (message.contains("大小超过") || message.contains("过大")) {
            return "FILE_TOO_LARGE";
        } else if (message.contains("类型") || message.contains("扩展名")) {
            return "INVALID_FILE_TYPE";
        } else if (message.contains("文件名")) {
            return "INVALID_FILE_NAME";
        } else if (message.contains("伪装") || message.contains("不匹配")) {
            return "FILE_TYPE_MISMATCH";
        } else {
            return "INVALID_FILE";
        }
    }
}
