package com.alumni.repository;

import com.alumni.entity.Need;
import com.alumni.entity.enums.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 需求数据访问接口
 */
@Repository
public interface NeedRepository extends JpaRepository<Need, Integer> {

    /**
     * 根据用户ID查找需求列表
     */
    List<Need> findByUserId(Integer userId);

    /**
     * 根据状态查找需求列表
     */
    List<Need> findByStatus(PostStatus status);

    /**
     * 根据分类查找需求列表
     */
    List<Need> findByCategory(String category);

    /**
     * 查找未删除的需求列表
     */
    List<Need> findByDeleted(Integer deleted);

    /**
     * 根据ID和删除状态查找需求
     */
    Optional<Need> findByIdAndDeleted(Integer id, Integer deleted);

    /**
     * 分页查询所有未删除的需求
     */
    Page<Need> findByDeleted(Integer deleted, Pageable pageable);

    /**
     * 分页查询用户的需求
     */
    Page<Need> findByUserIdAndDeleted(Integer userId, Integer deleted, Pageable pageable);

    /**
     * 分页查询指定状态的需求
     */
    Page<Need> findByStatusAndDeleted(PostStatus status, Integer deleted, Pageable pageable);

    /**
     * 分页查询指定分类的需求
     */
    Page<Need> findByCategoryAndDeleted(String category, Integer deleted, Pageable pageable);

    /**
     * 分页查询指定分类和状态的需求
     */
    Page<Need> findByCategoryAndStatusAndDeleted(String category, PostStatus status, Integer deleted, Pageable pageable);

    /**
     * 查找活跃的需求列表（分页）
     */
    @Query("SELECT n FROM Need n WHERE n.deleted = 0 AND n.status = :status ORDER BY n.createdAt DESC")
    List<Need> findActiveNeeds(@Param("status") PostStatus status, Pageable pageable);

    /**
     * 根据关键词搜索需求
     */
    @Query("SELECT n FROM Need n WHERE n.deleted = 0 AND (n.title LIKE %:keyword% OR n.content LIKE %:keyword%)")
    List<Need> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 分页搜索需求（按关键词）
     */
    @Query("SELECT n FROM Need n WHERE n.deleted = 0 AND (n.title LIKE %:keyword% OR n.content LIKE %:keyword%)")
    Page<Need> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 统计用户的需求数量
     */
    long countByUserIdAndDeleted(Integer userId, Integer deleted);

    /**
     * 软删除需求
     */
    @Modifying
    @Query("UPDATE Need n SET n.deleted = 1 WHERE n.id = :id")
    int softDeleteById(@Param("id") Integer id);

    /**
     * 增加浏览计数
     */
    @Modifying
    @Query("UPDATE Need n SET n.viewCount = n.viewCount + 1 WHERE n.id = :id")
    int incrementViewCount(@Param("id") Integer id);

    /**
     * 综合搜索需求（支持分类、学院、地区、年份、关键词筛选）
     */
    @Query("SELECT n FROM Need n JOIN User u ON n.userId = u.id " +
           "WHERE n.deleted = :deleted AND n.status = :status " +
           "AND (:category IS NULL OR :category = '' OR n.category = :category) " +
           "AND (:college IS NULL OR :college = '' OR u.college = :college) " +
           "AND (:location IS NULL OR :location = '' OR n.location = :location) " +
           "AND (:year IS NULL OR u.graduationYear = :year) " +
           "AND (:keyword IS NULL OR :keyword = '' OR n.title LIKE %:keyword% OR n.content LIKE %:keyword%)")
    Page<Need> searchNeeds(
            @Param("category") String category,
            @Param("college") String college,
            @Param("location") String location,
            @Param("year") Integer year,
            @Param("keyword") String keyword,
            @Param("status") PostStatus status,
            @Param("deleted") Integer deleted,
            Pageable pageable);

    /**
     * 分页查询热门需求（按浏览量排序，只查询已发布的帖子）
     */
    @Query("SELECT n FROM Need n WHERE n.deleted = 0 AND n.status = :status " +
           "AND (:keyword IS NULL OR :keyword = '' OR n.title LIKE %:keyword% OR n.content LIKE %:keyword%)")
    Page<Need> findHotNeeds(
            @Param("status") PostStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    /**
     * 统计热门需求数量（只查询已发布的帖子）
     */
    @Query("SELECT COUNT(n) FROM Need n WHERE n.deleted = 0 AND n.status = :status " +
           "AND (:keyword IS NULL OR :keyword = '' OR n.title LIKE %:keyword% OR n.content LIKE %:keyword%)")
    long countHotNeeds(
            @Param("status") PostStatus status,
            @Param("keyword") String keyword);
}
