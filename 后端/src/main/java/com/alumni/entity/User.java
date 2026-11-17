package com.alumni.entity;

import com.alumni.entity.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_email", columnList = "email"),
        @Index(name = "idx_users_status", columnList = "status"),
        @Index(name = "idx_users_college", columnList = "college"),
        @Index(name = "idx_users_graduation_year", columnList = "graduation_year")
})
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(length = 50)
    private String nickname;

    @Column(length = 255)
    @Builder.Default
    private String avatar = "/default-avatar.png";

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    /**
     * 学号（移动端注册需要）
     */
    @Column(name = "student_id", length = 50)
    private String studentId;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(length = 100)
    private String college;

    @Column(length = 100)
    private String major;

    @Column(name = "university_id")
    private Long universityId;

    @Column(name = "major_id")
    private Long majorId;

    @Column(length = 100)
    private String location;

    @Column(length = 100)
    private String company;

    @Column(length = 50)
    @Builder.Default
    private String role = "user";

    @Column(length = 255)
    private String position;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private UserStatus status = UserStatus.active;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========== 关联关系 ==========

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private UserPreference preference;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<UserBehavior> behaviors = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Need> needs = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Supply> supplies = new ArrayList<>();

    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Message> messages = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<CommunityPost> communityPosts = new ArrayList<>();

    // ========== 辅助方法 ==========

    @Transient
    public List<String> getSkillList() {
        if (skills == null || skills.isEmpty()) {
            return List.of();
        }
        return List.of(skills.split(","));
    }

    public void setSkillList(List<String> skillList) {
        this.skills = skillList == null || skillList.isEmpty() ? null : String.join(",", skillList);
    }

    @Transient
    public Boolean getIsAdmin() {
        return "admin".equalsIgnoreCase(this.role);
    }

    public void setIsAdmin(Boolean isAdmin) {
        if (isAdmin != null && isAdmin) {
            this.role = "admin";
        } else if ("admin".equalsIgnoreCase(this.role)) {
            this.role = "user";
        }
    }
}
