package com.alumni.entity;

import com.alumni.entity.enums.MatchSource;
import com.alumni.entity.enums.MatchStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 匹配记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "matches")
@EntityListeners(AuditingEntityListener.class)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demand_user_id", nullable = false)
    private Long demandUserId;

    @Column(name = "supply_user_id", nullable = false)
    private Long supplyUserId;

    @Column(name = "demand_post_id")
    private Long demandPostId;

    @Column(name = "supply_post_id")
    private Long supplyPostId;

    @Column(name = "match_score", precision = 5, scale = 2)
    private BigDecimal matchScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_source")
    @Builder.Default
    private MatchSource matchSource = MatchSource.hall;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MatchStatus status = MatchStatus.pending;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ========== 关联关系 ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demand_user_id", insertable = false, updatable = false)
    @JsonIgnore
    private User demandUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supply_user_id", insertable = false, updatable = false)
    @JsonIgnore
    private User supplyUser;
}
