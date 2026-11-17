package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 推荐理由DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationReasonDTO {
    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 推荐理由列表
     */
    private List<ReasonItem> reasons;

    /**
     * 分数详情
     */
    private Map<String, Double> scores;

    /**
     * AI解释
     */
    private String aiExplanation;

    /**
     * 推荐理由项
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReasonItem {
        private String type;
        private Boolean match;
        private String description;
    }
}
