package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 探索建议DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExplorationDTO {
    /**
     * 探索建议列表
     */
    private List<ExplorationSuggestion> suggestions;

    /**
     * 上次探索时间
     */
    private LocalDateTime lastExplorationAt;

    /**
     * 探索建议项
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExplorationSuggestion {
        private Long categoryId;
        private String categoryName;
        private String reason;
        private String reasonType;
    }
}
