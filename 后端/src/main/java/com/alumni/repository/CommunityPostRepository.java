package com.alumni.repository;

import com.alumni.entity.CommunityPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 社区帖子数据访问接口
 */
@Repository
public interface CommunityPostRepository extends JpaRepository<CommunityPost, Long> {

    /**
     * 根据用户ID查找帖子列表
     */
    List<CommunityPost> findByUserId(Long userId);

    /**
     * 查找未删除的帖子列表，按创建时间降序排列
     */
    List<CommunityPost> findByDeletedFalseOrderByCreatedAtDesc();

    /**
     * 查找所有活跃的帖子（分页）
     */
    @Query("SELECT p FROM CommunityPost p WHERE p.deleted = false ORDER BY p.createdAt DESC")
    List<CommunityPost> findAllActive(Pageable pageable);

    /**
     * 查找未删除的帖子列表（分页），按创建时间降序排列
     */
    Page<CommunityPost> findAllByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    /**
     * 根据用户ID查找未删除的帖子列表（分页），按创建时间降序排列
     */
    Page<CommunityPost> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);
}
