package com.alumni.entity.enums;

/**
 * 认证状态枚举
 */
public enum VerificationStatus {
    /**
     * 待审核
     */
    pending,
    
    /**
     * 已通过
     */
    approved,
    
    /**
     * 已拒绝
     */
    rejected
}
