package com.alumni.dto;

import lombok.Data;

/**
 * 匹配描述生成请求
 */
@Data
public class MatchDescriptionRequest {
    /**
     * 源帖子ID
     */
    private Long sourceId;

    /**
     * 源帖子标题
     */
    private String sourceTitle;

    /**
     * 源帖子分类
     */
    private String sourceCategory;

    /**
     * 源帖子标签
     */
    private String sourceTags;

    /**
     * 源帖子描述
     */
    private String sourceDescription;

    /**
     * 目标帖子ID
     */
    private Long targetId;

    /**
     * 目标帖子标题
     */
    private String targetTitle;

    /**
     * 目标帖子分类
     */
    private String targetCategory;

    /**
     * 目标帖子标签
     */
    private String targetTags;

    /**
     * 目标帖子描述
     */
    private String targetDescription;

    /**
     * 匹配分数
     */
    private Integer matchScore;
}
