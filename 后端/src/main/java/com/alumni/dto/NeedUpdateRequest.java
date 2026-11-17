package com.alumni.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 更新需求请求 DTO
 */
@Data
public class NeedUpdateRequest {

    /**
     * 需求ID
     */
    @NotNull(message = "需求ID不能为空")
    private Integer id;

    /**
     * 标题
     */
    @Size(max = 255, message = "标题长度不能超过255个字符")
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 分类
     */
    @Size(max = 50, message = "分类长度不能超过50个字符")
    private String category;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 地点
     */
    @Size(max = 100, message = "地点长度不能超过100个字符")
    private String location;

    /**
     * 预算
     */
    private BigDecimal budget;

    /**
     * 状态
     */
    private String status;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;
}
