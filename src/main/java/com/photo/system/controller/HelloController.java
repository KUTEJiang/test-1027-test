package com.photo.system.controller;

import com.photo.system.dto.HelloResponse;
import com.photo.system.service.HelloService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Hello World API 控制器
 * 提供系统健康检查端点
 * 
 * @author Photo System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HelloController {
    
    private final HelloService helloService;
    
    /**
     * Hello World 接口
     * 用于快速验证系统是否正常运行
     * 
     * @return HelloResponse JSON格式响应
     */
    @GetMapping("/hello")
    public ResponseEntity<HelloResponse> hello() {
        log.info("收到 Hello World 请求");
        
        HelloResponse response = helloService.getHelloMessage();
        
        log.info("返回 Hello World 响应: code={}, message={}, timestamp={}", 
                response.getCode(), response.getMessage(), response.getTimestamp());
        
        return ResponseEntity.ok(response);
    }
}
