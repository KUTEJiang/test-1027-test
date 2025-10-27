package com.photo.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Todo 配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "todo")
public class TodoConfig {
    
    /**
     * 标题最大长度
     */
    private int maxTitleLength = 100;
    
    /**
     * 描述最大长度
     */
    private int maxDescriptionLength = 500;
    
    /**
     * 默认分页大小
     */
    private int defaultPageSize = 10;
    
    /**
     * 最大分页大小
     */
    private int maxPageSize = 100;
}
