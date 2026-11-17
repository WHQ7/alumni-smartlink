package com.alumni.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 用户偏好实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_preferences")
@EntityListeners(AuditingEntityListener.class)
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    /**
     * 分类权重（JSON格式）
     */
    @Column(name = "category_weights", columnDefinition = "TEXT")
    private String categoryWeights;

    /**
     * 关键词权重（JSON格式）
     */
    @Column(name = "keyword_weights", columnDefinition = "TEXT")
    private String keywordWeights;

    /**
     * 行业权重（JSON格式）
     */
    @Column(name = "industry_weights", columnDefinition = "TEXT")
    private String industryWeights;

    /**
     * 长期偏好（JSON格式）
     */
    @Column(name = "long_term_preferences", columnDefinition = "TEXT")
    private String longTermPreferences;

    /**
     * 短期偏好（JSON格式）
     */
    @Column(name = "short_term_preferences", columnDefinition = "TEXT")
    private String shortTermPreferences;

    /**
     * 探索配置（JSON格式）
     */
    @Column(name = "exploration_config", columnDefinition = "TEXT")
    private String explorationConfig;

    /**
     * 已探索的分类（JSON格式）
     */
    @Column(name = "explored_categories", columnDefinition = "TEXT")
    private String exploredCategories;

    /**
     * AI诊断结果（JSON格式）
     */
    @Column(name = "ai_diagnosis_result", columnDefinition = "TEXT")
    private String aiDiagnosisResult;

    /**
     * 上次探索时间
     */
    @Column(name = "last_exploration_at")
    private LocalDateTime lastExplorationAt;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========== 关联关系 ==========

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @JsonIgnore
    private User user;
}
