package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 供给 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplyDTO {
    private Integer id;
    private Long userId;
    private String title;
    private String content;
    private String category;
    private String tags;
    private String aiKeywords;
    private String status;
    private Integer viewCount;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 扩展字段
    private String userNickname;
    private String userAvatar;
    private String userStatus;
    private Boolean userVerified;
    private List<String> tagList;
    private List<String> aiKeywordList;
    
    /**
     * 获取标签列表
     */
    public List<String> getTagList() {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        return List.of(tags.split(","));
    }
    
    /**
     * 获取 AI 关键词列表
     */
    public List<String> getAiKeywordList() {
        if (aiKeywords == null || aiKeywords.isEmpty()) {
            return List.of();
        }
        return List.of(aiKeywords.split(","));
    }
}
