package com.photo.system.util;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件类型检测器
 * 基于文件魔数(Magic Number)检测真实文件类型
 */
@Component
public class FileTypeDetector {
    
    private static final Tika tika = new Tika();
    
    /**
     * 文件魔数映射表
     */
    private static final Map<String, byte[]> MAGIC_NUMBERS = new HashMap<>();
    
    static {
        // JPG/JPEG
        MAGIC_NUMBERS.put("jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        MAGIC_NUMBERS.put("jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        
        // PNG
        MAGIC_NUMBERS.put("png", new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        });
        
        // GIF
        MAGIC_NUMBERS.put("gif", new byte[]{0x47, 0x49, 0x46, 0x38});
        
        // BMP
        MAGIC_NUMBERS.put("bmp", new byte[]{0x42, 0x4D});
    }
    
    /**
     * 检测文件真实类型(使用Apache Tika)
     * 
     * @param inputStream 文件输入流
     * @return MIME类型
     */
    public String detectMimeType(InputStream inputStream) throws IOException {
        return tika.detect(inputStream);
    }
    
    /**
     * 验证文件类型是否与扩展名匹配
     * 
     * @param inputStream 文件输入流
     * @param extension 声称的扩展名
     * @return true表示匹配,false表示不匹配
     */
    public boolean validateFileType(InputStream inputStream, String extension) throws IOException {
        if (!inputStream.markSupported()) {
            throw new IllegalArgumentException("InputStream must support mark/reset");
        }
        
        extension = extension.toLowerCase();
        byte[] magicNumber = MAGIC_NUMBERS.get(extension);
        
        if (magicNumber == null) {
            // 对于没有魔数定义的类型,使用Tika检测
            return validateWithTika(inputStream, extension);
        }
        
        // 读取文件头
        inputStream.mark(magicNumber.length);
        byte[] fileHeader = new byte[magicNumber.length];
        int bytesRead = inputStream.read(fileHeader);
        inputStream.reset();
        
        if (bytesRead < magicNumber.length) {
            return false;
        }
        
        // 比较魔数
        for (int i = 0; i < magicNumber.length; i++) {
            if (fileHeader[i] != magicNumber[i]) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 使用Tika验证文件类型
     */
    private boolean validateWithTika(InputStream inputStream, String extension) throws IOException {
        String mimeType = detectMimeType(inputStream);
        
        // MIME类型映射
        Map<String, String> mimeTypeMap = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "gif", "image/gif",
            "bmp", "image/bmp",
            "webp", "image/webp"
        );
        
        String expectedMimeType = mimeTypeMap.get(extension);
        return expectedMimeType != null && mimeType.contains(expectedMimeType);
    }
    
    /**
     * 检查是否为支持的图片类型
     */
    public boolean isSupportedImageType(String mimeType) {
        return mimeType != null && (
            mimeType.equals("image/jpeg") ||
            mimeType.equals("image/png") ||
            mimeType.equals("image/gif") ||
            mimeType.equals("image/bmp") ||
            mimeType.equals("image/webp")
        );
    }
}
