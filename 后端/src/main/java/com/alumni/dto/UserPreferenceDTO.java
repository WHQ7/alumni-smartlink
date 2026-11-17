package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户偏好DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferenceDTO {
    private Long id;
    private Long userId;
    private Map<Long, Double> categoryWeights;
    private Map<String, Double> keywordWeights;
    private Map<String, Double> industryWeights;
    private LocalDateTime updatedAt;
}
