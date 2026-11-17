package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI诊断DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIDiagnosisDTO {
    /**
     * 核心兴趣
     */
    private List<String> coreInterests;

    /**
     * 建议
     */
    private List<String> suggestions;

    /**
     * 推荐标签
     */
    private List<String> recommendedTags;

    /**
     * 探索建议
     */
    private List<String> explorationSuggestions;

    /**
     * 诊断时间
     */
    private LocalDateTime diagnosedAt;
}
