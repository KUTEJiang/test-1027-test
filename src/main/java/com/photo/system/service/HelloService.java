package com.photo.system.service;

import com.photo.system.dto.HelloResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Hello World 服务类
 * 负责生成 Hello World 响应消息
 * 
 * @author Photo System
 * @version 1.0.0
 */
@Slf4j
@Service
public class HelloService {
    
    /**
     * 获取 Hello World 消息
     * 
     * @return HelloResponse 响应对象
     */
    public HelloResponse getHelloMessage() {
        log.info("处理 Hello World 请求");
        
        // 生成当前时间戳(ISO 8601格式)
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        // 构建响应对象
        HelloResponse response = new HelloResponse(
                200,
                "Hello World",
                timestamp
        );
        
        log.info("生成 Hello World 响应: {}", response);
        return response;
    }
}
