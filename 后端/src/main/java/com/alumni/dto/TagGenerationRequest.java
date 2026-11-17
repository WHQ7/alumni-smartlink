package com.alumni.dto;

import lombok.Data;

/**
 * 标签生成请求
 */
@Data
public class TagGenerationRequest {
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
