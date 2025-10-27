package com.photo.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Hello World API 响应数据传输对象
 * 
 * @author Photo System
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelloResponse {
    
    /**
     * 响应状态码
     */
    private Integer code;
    
    /**
     * 消息内容
     */
    private String message;
    
    /**
     * 响应时间戳(ISO 8601格式)
     */
    private String timestamp;
}
