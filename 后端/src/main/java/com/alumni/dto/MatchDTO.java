package com.alumni.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 匹配结果传输对象
 * 用于列表展示的简化匹配结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchDTO {
    
    /**
     * 帖子ID
     */
    private Integer postId;
    
    /**
     * 帖子类型：need 或 supply
     */
    private String postType;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 内容摘要
     */
    private String contentSummary;
    
    /**
     * 匹配分数 (0-100)
     */
    private Integer matchScore;
    
    /**
     * 主要匹配原因
     */
    private String primaryMatchReason;
    
    /**
     * 类别
     */
    private String category;
    
    /**
     * 标签
     */
    private List<String> tags;
    
    /**
     * 发布者昵称
     */
    private String publisherNickname;
    
    /**
     * 发布者头像
     */
    private String publisherAvatar;
    
    /**
     * 发布者是否已认证
     */
    private Boolean publisherVerified;
    
    /**
     * 创建时间
     */
    private java.time.LocalDateTime createdAt;
    
    /**
     * 从 MatchResultDTO 转换
     */
    public static MatchDTO fromMatchResultDTO(MatchResultDTO result) {
        MatchDTO dto = new MatchDTO();
        dto.setPostId(result.getPostId());
        dto.setPostType(result.getPostType());
        dto.setTitle(result.getTitle());
        
        // 内容摘要（最多100字符）
        String content = result.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentSummary(content.substring(0, 100) + "...");
        } else {
            dto.setContentSummary(content);
        }
        
        dto.setMatchScore(result.getMatchScore());
        
        // 主要匹配原因（取第一个）
        if (result.getMatchReasons() != null && !result.getMatchReasons().isEmpty()) {
            dto.setPrimaryMatchReason(result.getMatchReasons().get(0));
        }
        
        dto.setCategory(result.getCategory());
        dto.setTags(result.getTags());
        
        if (result.getPublisher() != null) {
            dto.setPublisherNickname(result.getPublisher().getNickname());
            dto.setPublisherAvatar(result.getPublisher().getAvatar());
            dto.setPublisherVerified(result.getPublisher().getIsVerified());
        }
        
        dto.setCreatedAt(result.getCreatedAt());
        
        return dto;
    }
}
