package com.alumni.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * DeepSeek API 配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekConfig {
    /**
     * DeepSeek API Key
     */
    private String apiKey;

    /**
     * DeepSeek API URL
     */
    private String apiUrl;

    /**
     * 使用的模型名称
     */
    private String model;

    /**
     * 请求超时时间（毫秒）
     */
    private Integer timeout;
}
