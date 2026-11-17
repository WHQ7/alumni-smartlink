package com.alumni.repository;

import com.alumni.entity.CommunityComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunityCommentRepository extends JpaRepository<CommunityComment, Long> {

    List<CommunityComment> findByPostIdOrderByCreatedAtDesc(Long postId);

    Page<CommunityComment> findByPostIdOrderByCreatedAtDesc(Long postId, Pageable pageable);

    @Query("SELECT c.postId, COUNT(c) FROM CommunityComment c WHERE c.postId IN :postIds GROUP BY c.postId")
    List<Object[]> countByPostIds(@Param("postIds") List<Long> postIds);
}
