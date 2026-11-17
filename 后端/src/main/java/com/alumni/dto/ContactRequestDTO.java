package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 联系请求响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactRequestDTO {
    /**
     * 请求ID
     */
    private Long id;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 帖子标题
     */
    private String postTitle;

    /**
     * 请求者ID
     */
    private Long requesterId;

    /**
     * 请求者名称
     */
    private String requesterName;

    /**
     * 请求者头像
     */
    private String requesterAvatar;

    /**
     * 目标用户ID
     */
    private Long targetUserId;

    /**
     * 目标用户名称
     */
    private String targetUserName;

    /**
     * 请求消息
     */
    private String message;

    /**
     * 请求状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
