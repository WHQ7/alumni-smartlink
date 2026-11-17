package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 长期偏好DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LongTermPreferenceDTO {
    /**
     * 行业偏好
     */
    private List<String> industries;

    /**
     * 合作类型偏好
     */
    private List<String> cooperationTypes;

    /**
     * 地区偏好
     */
    private List<String> regions;

    /**
     * 是否优先校友
     */
    private Boolean preferAlumni;

    /**
     * 身份标签
     */
    private List<String> identityTags;
}
