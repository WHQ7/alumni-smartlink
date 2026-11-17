package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 偏好更新请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceUpdateRequest {
    /**
     * 分类权重
     */
    private Map<Long, Double> categoryWeights;

    /**
     * 关键词权重
     */
    private Map<String, Double> keywordWeights;

    /**
     * 行业权重
     */
    private Map<String, Double> industryWeights;
}
