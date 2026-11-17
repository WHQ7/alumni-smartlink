package com.alumni.entity;

import com.alumni.entity.enums.PostStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 需求实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "need", indexes = {
        @Index(name = "idx_need_user_id", columnList = "user_id"),
        @Index(name = "idx_need_status", columnList = "status"),
        @Index(name = "idx_need_category", columnList = "category"),
        @Index(name = "idx_need_deleted", columnList = "deleted"),
        @Index(name = "idx_need_created_at", columnList = "created_at"),
        @Index(name = "idx_need_status_deleted", columnList = "status, deleted"),
        @Index(name = "idx_need_user_deleted", columnList = "user_id, deleted")
})
@EntityListeners(AuditingEntityListener.class)
public class Need {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    private String category;

    @Column(length = 500)
    private String tags;

    @Column(name = "ai_keywords", length = 500)
    private String aiKeywords;

    @Column(length = 100)
    private String location;

    @Column(name = "user_id")
    private Integer userId;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PostStatus status = PostStatus.published;

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "deleted")
    @Builder.Default
    private Integer deleted = 0;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========== 关联关系 ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @JsonIgnore
    private User user;

    // ========== 辅助方法 ==========

    @Transient
    public List<String> getTagList() {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        return List.of(tags.split(","));
    }

    public void setTagList(List<String> tagList) {
        this.tags = tagList == null || tagList.isEmpty() ? null : String.join(",", tagList);
    }

    @Transient
    public List<String> getAiKeywordList() {
        if (aiKeywords == null || aiKeywords.isEmpty()) {
            return List.of();
        }
        return List.of(aiKeywords.split(","));
    }

    public void setAiKeywordList(List<String> keywordList) {
        this.aiKeywords = keywordList == null || keywordList.isEmpty() ? null : String.join(",", keywordList);
    }
}
