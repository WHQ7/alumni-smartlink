package com.alumni.entity;

import com.alumni.entity.enums.ContactRequestStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 联系申请实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "contact_requests")
@EntityListeners(AuditingEntityListener.class)
public class ContactRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    @Column(name = "target_user_id", nullable = false)
    private Long targetUserId;

    @Column(name = "post_id")
    private Long postId;

    /**
     * 帖子类型：need/supply
     */
    @Column(name = "post_type")
    private String postType;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ContactRequestStatus status = ContactRequestStatus.pending;

    @Column(columnDefinition = "TEXT")
    private String message;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ========== 关联关系 ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", insertable = false, updatable = false)
    @JsonIgnore
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_user_id", insertable = false, updatable = false)
    @JsonIgnore
    private User targetUser;
}
