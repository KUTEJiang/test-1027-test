package com.photo.system.validator;

import com.photo.system.exception.InvalidFileException;
import com.photo.system.util.FileNameGenerator;
import com.photo.system.util.FileTypeDetector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 文件验证器
 * 负责验证上传文件的合法性和安全性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileValidator {
    
    private final FileNameGenerator fileNameGenerator;
    private final FileTypeDetector fileTypeDetector;
    
    @Value("${file.upload.max-size:10485760}")
    private Long maxFileSize;
    
    @Value("${file.upload.allowed-types:jpg,jpeg,png,gif,bmp,webp}")
    private String allowedTypes;
    
    @Value("${file.security.check-magic-number:true}")
    private Boolean checkMagicNumber;
    
    /**
     * 危险字符正则表达式
     */
    private static final Pattern DANGEROUS_PATTERN = Pattern.compile("[\\\\/:\\*\\?\"<>\\|\\x00]");
    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile("\\.\\.");
    
    /**
     * 最大文件名长度
     */
    private static final int MAX_FILENAME_LENGTH = 255;
    
    /**
     * 验证上传文件
     * 
     * @param file 上传的文件
     * @throws InvalidFileException 文件验证失败
     */
    public void validateFile(MultipartFile file) {
        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            log.warn("文件上传失败: 文件为空");
            throw new InvalidFileException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            log.warn("文件上传失败: 文件名为空");
            throw new InvalidFileException("文件名不能为空");
        }
        
        // 2. 检查文件名长度
        if (originalFilename.length() > MAX_FILENAME_LENGTH) {
            log.warn("文件上传失败: 文件名过长 - {}", originalFilename);
            throw new InvalidFileException("文件名长度不能超过" + MAX_FILENAME_LENGTH + "字符", originalFilename);
        }
        
        // 3. 检查文件名安全性
        validateFileName(originalFilename);
        
        // 4. 检查文件大小
        if (file.getSize() > maxFileSize) {
            log.warn("文件上传失败: 文件过大 - {} bytes (最大: {} bytes)", file.getSize(), maxFileSize);
            throw new InvalidFileException("文件大小超过限制,最大允许" + (maxFileSize / 1024 / 1024) + "MB", originalFilename);
        }
        
        // 5. 检查文件类型
        String extension = fileNameGenerator.getFileExtension(originalFilename);
        validateFileExtension(extension, originalFilename);
        
        // 6. 检查文件魔数(可选)
        if (checkMagicNumber) {
            validateFileMagicNumber(file, extension, originalFilename);
        }
        
        log.debug("文件验证通过: {}", originalFilename);
    }
    
    /**
     * 验证文件名安全性
     */
    private void validateFileName(String fileName) {
        // 检查路径遍历攻击
        if (PATH_TRAVERSAL_PATTERN.matcher(fileName).find()) {
            log.warn("文件上传失败: 文件名包含路径遍历字符 - {}", fileName);
            throw new InvalidFileException("文件名包含非法字符", fileName);
        }
        
        // 检查危险字符
        if (DANGEROUS_PATTERN.matcher(fileName).find()) {
            log.warn("文件上传失败: 文件名包含危险字符 - {}", fileName);
            throw new InvalidFileException("文件名包含非法字符", fileName);
        }
    }
    
    /**
     * 验证文件扩展名
     */
    private void validateFileExtension(String extension, String fileName) {
        if (extension.isEmpty()) {
            log.warn("文件上传失败: 无文件扩展名 - {}", fileName);
            throw new InvalidFileException("文件必须有扩展名", fileName);
        }
        
        List<String> allowedTypeList = Arrays.asList(allowedTypes.split(","));
        if (!allowedTypeList.contains(extension)) {
            log.warn("文件上传失败: 不支持的文件类型 - {}", extension);
            throw new InvalidFileException("不支持的文件类型: " + extension + ",仅支持: " + allowedTypes, fileName);
        }
    }
    
    /**
     * 验证文件魔数
     */
    private void validateFileMagicNumber(MultipartFile file, String extension, String fileName) {
        try (InputStream inputStream = file.getInputStream()) {
            boolean isValid = fileTypeDetector.validateFileType(inputStream, extension);
            if (!isValid) {
                log.warn("文件上传失败: 文件类型伪装 - 声称为{},但实际不符", extension);
                throw new InvalidFileException("文件类型验证失败,文件头与扩展名不匹配", fileName);
            }
        } catch (IOException e) {
            log.error("文件类型验证失败: {}", e.getMessage(), e);
            throw new InvalidFileException("文件类型验证过程出错", fileName);
        }
    }
    
    /**
     * 批量验证文件
     */
    public void validateFiles(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new InvalidFileException("未选择文件");
        }
        
        for (MultipartFile file : files) {
            validateFile(file);
        }
    }
}
