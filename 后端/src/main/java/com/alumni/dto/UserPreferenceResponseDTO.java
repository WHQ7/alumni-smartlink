package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户偏好响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreferenceResponseDTO {
    private Long userId;
    private LongTermPreferenceDTO longTerm;
    private ShortTermPreferenceDTO shortTerm;
    private ExplorationDTO exploration;
    private AIDiagnosisDTO aiDiagnosis;
    private LocalDateTime lastUpdated;
}
