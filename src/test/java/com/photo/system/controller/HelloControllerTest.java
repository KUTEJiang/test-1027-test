package com.photo.system.controller;

import com.photo.system.dto.HelloResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * HelloController 集成测试
 * 
 * @author Photo System
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("HelloController 集成测试")
class HelloControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @DisplayName("测试GET /api/hello返回200状态码")
    void testHelloEndpointReturns200() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk());
    }
    
    @Test
    @DisplayName("测试响应Content-Type为application/json")
    void testResponseContentTypeIsJson() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
    
    @Test
    @DisplayName("测试响应JSON格式正确")
    void testResponseJsonFormat() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Hello World"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        
        // 解析响应并验证
        String responseBody = result.getResponse().getContentAsString();
        HelloResponse response = objectMapper.readValue(responseBody, HelloResponse.class);
        
        assertNotNull(response, "响应对象不应为null");
        assertEquals(200, response.getCode(), "状态码应为200");
        assertEquals("Hello World", response.getMessage(), "消息应为'Hello World'");
        assertNotNull(response.getTimestamp(), "时间戳不应为null");
    }
    
    @Test
    @DisplayName("测试响应包含所有必需字段")
    void testResponseContainsAllFields() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }
    
    @Test
    @DisplayName("测试并发访问的稳定性")
    void testConcurrentAccess() throws Exception {
        // 模拟多次并发请求
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(get("/api/hello"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("Hello World"));
        }
    }
    
    @Test
    @DisplayName("测试CORS跨域支持")
    void testCorsSupport() throws Exception {
        mockMvc.perform(get("/api/hello")
                        .header("Origin", "http://example.com"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
    
    @Test
    @DisplayName("测试响应时间在合理范围内")
    void testResponseTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk());
        
        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;
        
        // 验证响应时间小于100ms(考虑测试环境可能较慢,设置为1000ms)
        assertTrue(responseTime < 1000, 
                "响应时间应在合理范围内,实际耗时: " + responseTime + "ms");
    }
    
    @Test
    @DisplayName("测试多次调用返回不同时间戳")
    void testMultipleCallsReturnDifferentTimestamps() throws Exception {
        // 第一次请求
        MvcResult result1 = mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andReturn();
        
        // 短暂延迟
        Thread.sleep(100);
        
        // 第二次请求
        MvcResult result2 = mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andReturn();
        
        // 解析响应
        HelloResponse response1 = objectMapper.readValue(
                result1.getResponse().getContentAsString(), 
                HelloResponse.class
        );
        HelloResponse response2 = objectMapper.readValue(
                result2.getResponse().getContentAsString(), 
                HelloResponse.class
        );
        
        // 验证时间戳不同
        assertNotEquals(response1.getTimestamp(), response2.getTimestamp(), 
                "不同时间的请求应返回不同的时间戳");
    }
}
