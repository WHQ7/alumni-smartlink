package com.alumni.dto;

import lombok.Data;

/**
 * 关键词提取请求
 */
@Data
public class KeywordExtractionRequest {
    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子分类
     */
    private String category;

    /**
     * 帖子描述
     */
    private String description;
}
