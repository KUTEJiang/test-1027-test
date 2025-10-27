package com.photo.system.service;

import com.photo.system.dto.HelloResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HelloService 单元测试
 * 
 * @author Photo System
 * @version 1.0.0
 */
@DisplayName("HelloService 单元测试")
class HelloServiceTest {
    
    private HelloService helloService;
    
    @BeforeEach
    void setUp() {
        helloService = new HelloService();
    }
    
    @Test
    @DisplayName("测试生成Hello World响应")
    void testGetHelloMessage() {
        // 执行
        HelloResponse response = helloService.getHelloMessage();
        
        // 验证
        assertNotNull(response, "响应对象不应为null");
        assertEquals(200, response.getCode(), "状态码应为200");
        assertEquals("Hello World", response.getMessage(), "消息应为'Hello World'");
        assertNotNull(response.getTimestamp(), "时间戳不应为null");
    }
    
    @Test
    @DisplayName("测试响应字段完整性")
    void testResponseFieldCompleteness() {
        // 执行
        HelloResponse response = helloService.getHelloMessage();
        
        // 验证所有字段都不为null
        assertNotNull(response.getCode(), "code字段不应为null");
        assertNotNull(response.getMessage(), "message字段不应为null");
        assertNotNull(response.getTimestamp(), "timestamp字段不应为null");
    }
    
    @Test
    @DisplayName("测试时间戳格式符合ISO 8601标准")
    void testTimestampFormat() {
        // 执行
        HelloResponse response = helloService.getHelloMessage();
        
        // 验证时间戳格式
        assertDoesNotThrow(() -> {
            LocalDateTime.parse(response.getTimestamp(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }, "时间戳应符合ISO 8601标准格式");
    }
    
    @Test
    @DisplayName("测试时间戳接近当前时间")
    void testTimestampIsRecent() {
        // 执行
        LocalDateTime before = LocalDateTime.now();
        HelloResponse response = helloService.getHelloMessage();
        LocalDateTime after = LocalDateTime.now();
        
        // 解析响应中的时间戳
        LocalDateTime responseTime = LocalDateTime.parse(
                response.getTimestamp(), 
                DateTimeFormatter.ISO_LOCAL_DATE_TIME
        );
        
        // 验证时间戳在合理范围内
        assertTrue(
                responseTime.isAfter(before.minusSeconds(1)) && 
                responseTime.isBefore(after.plusSeconds(1)),
                "时间戳应接近当前时间"
        );
    }
    
    @Test
    @DisplayName("测试响应数据类型正确性")
    void testResponseDataTypes() {
        // 执行
        HelloResponse response = helloService.getHelloMessage();
        
        // 验证数据类型
        assertTrue(response.getCode() instanceof Integer, "code应为Integer类型");
        assertTrue(response.getMessage() instanceof String, "message应为String类型");
        assertTrue(response.getTimestamp() instanceof String, "timestamp应为String类型");
    }
    
    @Test
    @DisplayName("测试多次调用返回一致的格式")
    void testMultipleCallsReturnConsistentFormat() {
        // 执行多次调用
        HelloResponse response1 = helloService.getHelloMessage();
        HelloResponse response2 = helloService.getHelloMessage();
        
        // 验证格式一致性
        assertEquals(response1.getCode(), response2.getCode(), "状态码应保持一致");
        assertEquals(response1.getMessage(), response2.getMessage(), "消息应保持一致");
        assertNotNull(response1.getTimestamp(), "时间戳1不应为null");
        assertNotNull(response2.getTimestamp(), "时间戳2不应为null");
    }
}
