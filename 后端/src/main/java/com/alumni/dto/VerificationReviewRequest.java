package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 审核请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationReviewRequest {

    /**
     * 审核备注
     */
    private String reviewNote;
}
