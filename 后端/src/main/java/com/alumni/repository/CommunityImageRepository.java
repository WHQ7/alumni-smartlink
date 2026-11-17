package com.alumni.repository;

import com.alumni.entity.CommunityImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunityImageRepository extends JpaRepository<CommunityImage, Long> {

    List<CommunityImage> findByPostId(Long postId);

    @Query("SELECT i FROM CommunityImage i WHERE i.postId IN :postIds ORDER BY i.postId, i.createdAt ASC")
    List<CommunityImage> findByPostIds(@Param("postIds") List<Long> postIds);
}
