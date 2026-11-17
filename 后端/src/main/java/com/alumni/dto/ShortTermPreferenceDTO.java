package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 短期偏好DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortTermPreferenceDTO {
    /**
     * 最近关注的关键词
     */
    private List<RecentKeyword> recentKeywords;

    /**
     * 当前需求
     */
    private List<CurrentNeed> currentNeeds;

    /**
     * 临时兴趣
     */
    private List<TemporaryInterest> temporaryInterests;

    /**
     * 最近关注的关键词
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentKeyword {
        private String keyword;
        private Double weight;
        private LocalDateTime updatedAt;
    }

    /**
     * 当前需求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentNeed {
        private String need;
        private LocalDateTime expireAt;
    }

    /**
     * 临时兴趣
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemporaryInterest {
        private Long categoryId;
        private String categoryName;
        private Double weight;
        private LocalDateTime expireAt;
    }
}
