package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 需求传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NeedDTO {

    /**
     * 需求ID
     */
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 分类
     */
    private String category;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * AI关键词列表
     */
    private List<String> aiKeywords;

    /**
     * 地点
     */
    private String location;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 用户昵称
     */
    private String userNickname;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户状态
     */
    private String userStatus;

    /**
     * 用户是否已认证
     */
    private Boolean userVerified;

    /**
     * 预算
     */
    private BigDecimal budget;

    /**
     * 状态
     */
    private String status;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
