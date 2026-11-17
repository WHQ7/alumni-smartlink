package com.alumni.repository;

import com.alumni.entity.CommunityLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommunityLikeRepository extends JpaRepository<CommunityLike, Long> {

    Optional<CommunityLike> findByPostIdAndUserId(Long postId, Long userId);

    Long countByPostId(Long postId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    @Query("SELECT l.postId FROM CommunityLike l WHERE l.postId IN :postIds AND l.userId = :userId")
    List<Long> findPostIdsLikedByUser(@Param("postIds") List<Long> postIds, @Param("userId") Long userId);
}
