package com.alumni.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 匹配结果详情DTO
 * 包含各维度分数和TOPSIS信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResultDTO {
    
    /**
     * 帖子ID
     */
    private Integer postId;
    
    /**
     * 帖子类型：need 或 supply
     */
    private String postType;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 内容描述
     */
    private String content;
    
    /**
     * 匹配分数 (0-100)
     */
    private Integer matchScore;
    
    /**
     * 匹配原因列表
     */
    private List<String> matchReasons;
    
    /**
     * 标签
     */
    private List<String> tags;
    
    /**
     * AI关键词
     */
    private List<String> aiKeywords;
    
    /**
     * 类别
     */
    private String category;
    
    /**
     * 发布者信息
     */
    private PublisherDTO publisher;
    
    /**
     * TOPSIS信息
     */
    private TopsisInfoDTO topsisInfo;
    
    /**
     * 源帖子ID
     */
    private Integer sourcePostId;
    
    /**
     * 源帖子标题
     */
    private String sourcePostTitle;
    
    /**
     * 源帖子内容
     */
    private String sourcePostContent;
    
    /**
     * 源帖子标签
     */
    private List<String> sourcePostTags;
    
    /**
     * 源帖子类别
     */
    private String sourcePostCategory;
    
    /**
     * 源帖子类型（need/supply）
     */
    private String sourcePostType;
    
    /**
     * AI匹配描述
     */
    private String aiMatchDescription;
    
    /**
     * 创建时间
     */
    private java.time.LocalDateTime createdAt;

    /**
     * 发布者信息DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PublisherDTO {
        private Long id;
        private String nickname;
        private String avatar;
        private String college;
        private Integer graduationYear;
        private String company;
        private String position;
        private String status;
        private Boolean isVerified;
    }

    /**
     * TOPSIS信息DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopsisInfoDTO {
        /**
         * 贴近度（综合分数）
         */
        private Double closeness;
        
        /**
         * 到理想解的距离
         */
        private Double distanceToIdeal;
        
        /**
         * 到负理想解的距离
         */
        private Double distanceToNegativeIdeal;
        
        /**
         * 排名
         */
        private Integer rank;
        
        /**
         * 各维度分数
         */
        private Map<String, Double> dimensionScores;
    }
}
