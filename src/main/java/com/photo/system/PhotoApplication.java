package com.photo.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 照片上传下载系统启动类
 * 
 * @author Photo System
 * @version 1.0.0
 */
@SpringBootApplication
public class PhotoApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PhotoApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println("照片上传下载系统启动成功!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("API文档: http://localhost:8080/api/photos/health");
        System.out.println("===========================================\n");
    }
}
