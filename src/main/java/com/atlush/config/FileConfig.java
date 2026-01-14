package com.atlush.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类
 *
 * @author atlush
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.file")
public class FileConfig {
    
    /**
     * 论文文件上传路径（相对路径，相对于项目根目录）
     */
    private String uploadPath = "resource/data/papers";
}
