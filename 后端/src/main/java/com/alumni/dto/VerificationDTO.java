package com.alumni.dto;

import com.alumni.entity.enums.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 认证信息传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationDTO {

    /**
     * 认证申请ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户信息
     */
    private UserInfo user;

    /**
     * 认证状态
     */
    private VerificationStatus status;

    /**
     * 证明图片URL
     */
    private String idCardImage;

    /**
     * 审核备注
     */
    private String reviewNote;

    /**
     * 审核时间
     */
    private LocalDateTime reviewedAt;

    /**
     * 审核人ID
     */
    private Long reviewedBy;

    /**
     * 审核人姓名
     */
    private String reviewerName;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 用户信息嵌套类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String nickname;
        private String avatar;
        private String status;
    }
}
