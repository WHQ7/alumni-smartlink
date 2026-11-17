package com.alumni.repository;

import com.alumni.entity.UserBehavior;
import com.alumni.entity.enums.BehaviorType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户行为数据访问接口
 */
@Repository
public interface UserBehaviorRepository extends JpaRepository<UserBehavior, Long> {

    /**
     * 根据用户ID查找行为列表
     */
    List<UserBehavior> findByUserId(Long userId);

    /**
     * 根据用户ID和行为类型查找行为列表
     */
    List<UserBehavior> findByUserIdAndBehaviorType(Long userId, BehaviorType behaviorType);

    /**
     * 查找用户最近的行为记录（按创建时间降序）
     */
    @Query("SELECT b FROM UserBehavior b WHERE b.userId = :userId ORDER BY b.createdAt DESC")
    List<UserBehavior> findRecentBehaviors(@Param("userId") Long userId, Pageable pageable);

    /**
     * 查找用户最近的行为记录（限制数量）
     */
    default List<UserBehavior> findRecentBehaviors(Long userId, int limit) {
        return findRecentBehaviors(userId, org.springframework.data.domain.PageRequest.of(0, limit));
    }

    /**
     * 根据用户ID和帖子ID查找行为
     */
    List<UserBehavior> findByUserIdAndPostId(Long userId, Long postId);

    /**
     * 根据用户ID和分类ID查找行为列表
     */
    List<UserBehavior> findByUserIdAndCategoryId(Long userId, Long categoryId);

    /**
     * 统计用户行为数量
     */
    long countByUserId(Long userId);

    /**
     * 统计用户某类型行为数量
     */
    long countByUserIdAndBehaviorType(Long userId, BehaviorType behaviorType);
}
