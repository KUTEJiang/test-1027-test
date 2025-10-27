package com.photo.system.controller;

import com.photo.system.dto.ApiResponse;
import com.photo.system.dto.FileListResponse;
import com.photo.system.dto.UploadResponse;
import com.photo.system.service.PhotoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 照片控制器
 * 提供照片上传、下载、预览、删除等API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {
    
    private final PhotoService photoService;
    
    /**
     * 单文件上传
     * POST /api/photos/upload
     * 
     * @param file 上传的文件
     * @return 上传响应
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadPhoto(
            @RequestParam("file") MultipartFile file) {
        
        log.info("接收到文件上传请求: {}", file.getOriginalFilename());
        
        UploadResponse response = photoService.uploadPhoto(file);
        
        return ResponseEntity.ok(
            ApiResponse.success("文件上传成功", response)
        );
    }
    
    /**
     * 多文件上传
     * POST /api/photos/upload/batch
     * 
     * @param files 上传的文件数组
     * @return 上传响应列表
     */
    @PostMapping("/upload/batch")
    public ResponseEntity<ApiResponse<List<UploadResponse>>> uploadPhotos(
            @RequestParam("files") MultipartFile[] files) {
        
        log.info("接收到批量文件上传请求,共{}个文件", files.length);
        
        List<UploadResponse> responses = photoService.uploadPhotos(files);
        
        return ResponseEntity.ok(
            ApiResponse.success("文件批量上传成功", responses)
        );
    }
    
    /**
     * 文件下载
     * GET /api/photos/{filename}
     * 
     * @param fileName 文件名(可能包含路径)
     * @param request HTTP请求
     * @return 文件资源
     */
    @GetMapping("/**")
    public ResponseEntity<Resource> downloadPhoto(
            HttpServletRequest request) throws IOException {
        
        // 提取文件名(去掉/api/photos/前缀)
        String fileName = extractFileName(request);
        
        log.info("接收到文件下载请求: {}", fileName);
        
        Resource resource = photoService.downloadPhoto(fileName);
        String contentType = photoService.getContentType(fileName);
        
        // 编码文件名,处理中文
        String encodedFileName = URLEncoder.encode(
            resource.getFilename(), 
            StandardCharsets.UTF_8
        ).replace("+", "%20");
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + encodedFileName + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, 
                    String.valueOf(resource.contentLength()))
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }
    
    /**
     * 文件预览
     * GET /api/photos/preview/{filename}
     * 
     * @param fileName 文件名(可能包含路径)
     * @param request HTTP请求
     * @return 文件资源
     */
    @GetMapping("/preview/**")
    public ResponseEntity<Resource> previewPhoto(
            HttpServletRequest request) throws IOException {
        
        // 提取文件名(去掉/api/photos/preview/前缀)
        String fileName = extractFileNameForPreview(request);
        
        log.info("接收到文件预览请求: {}", fileName);
        
        Resource resource = photoService.previewPhoto(fileName);
        String contentType = photoService.getContentType(fileName);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CONTENT_LENGTH, 
                    String.valueOf(resource.contentLength()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Cache-Control", "max-age=86400") // 缓存1天
                .body(resource);
    }
    
    /**
     * 文件列表
     * GET /api/photos?page=1&size=20
     * 
     * @param page 页码(从1开始)
     * @param size 每页数量
     * @return 文件列表响应
     */
    @GetMapping
    public ResponseEntity<ApiResponse<FileListResponse>> getPhotoList(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        
        log.info("接收到文件列表请求: page={}, size={}", page, size);
        
        if (page < 1) {
            page = 1;
        }
        if (size < 1 || size > 100) {
            size = 20;
        }
        
        FileListResponse response = photoService.getPhotoList(page, size);
        
        return ResponseEntity.ok(
            ApiResponse.success("查询成功", response)
        );
    }
    
    /**
     * 删除文件
     * DELETE /api/photos/{filename}
     * 
     * @param fileName 文件名
     * @return 删除结果
     */
    @DeleteMapping("/{fileName:.+}")
    public ResponseEntity<ApiResponse<Object>> deletePhoto(
            @PathVariable String fileName) {
        
        log.info("接收到文件删除请求: {}", fileName);
        
        boolean deleted = photoService.deletePhoto(fileName);
        
        if (deleted) {
            return ResponseEntity.ok(
                ApiResponse.success("文件删除成功")
            );
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("文件不存在", "FILE_NOT_FOUND", 
                    "/api/photos/" + fileName));
        }
    }
    
    /**
     * 健康检查
     * GET /api/photos/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(
            ApiResponse.success("服务运行正常", "OK")
        );
    }
    
    /**
     * 提取文件名(处理下载请求)
     */
    private String extractFileName(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String prefix = "/api/photos/";
        
        if (requestURI.startsWith(prefix)) {
            return requestURI.substring(prefix.length());
        }
        
        return requestURI;
    }
    
    /**
     * 提取文件名(处理预览请求)
     */
    private String extractFileNameForPreview(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String prefix = "/api/photos/preview/";
        
        if (requestURI.startsWith(prefix)) {
            return requestURI.substring(prefix.length());
        }
        
        return requestURI;
    }
}
