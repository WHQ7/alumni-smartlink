package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 创建联系请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactRequestCreateRequest {
    /**
     * 目标用户ID（可选，如果提供postId则会自动获取）
     */
    private Long targetUserId;

    /**
     * 帖子ID（必填，用于确定目标用户）
     */
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    /**
     * 帖子类型（可选，demand表示需求，supply表示供给）
     * 如果不提供，会自动查询两个表
     */
    private String postType;

    /**
     * 申请理由
     */
    private String reason;

    /**
     * 自我介绍
     */
    private String selfIntro;

    /**
     * 请求消息（兼容旧字段）
     */
    private String message;
}
