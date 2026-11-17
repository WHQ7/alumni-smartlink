package com.alumni.repository;

import com.alumni.entity.Supply;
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
 * 供给数据访问接口
 */
@Repository
public interface SupplyRepository extends JpaRepository<Supply, Integer> {

    /**
     * 根据用户ID查找供给列表
     */
    List<Supply> findByUserId(Integer userId);

    /**
     * 根据状态查找供给列表
     */
    List<Supply> findByStatus(PostStatus status);

    /**
     * 根据分类查找供给列表
     */
    List<Supply> findByCategory(String category);

    /**
     * 查找未删除的供给列表
     */
    List<Supply> findByDeletedFalse();

    /**
     * 根据ID和删除状态查找供给
     */
    Optional<Supply> findByIdAndDeleted(Integer id, Integer deleted);

    /**
     * 分页查询用户的供给
     */
    Page<Supply> findByUserIdAndDeleted(Integer userId, Integer deleted, Pageable pageable);

    /**
     * 查找活跃的供给列表（分页）
     */
    @Query("SELECT s FROM Supply s WHERE s.deleted = 0 AND s.status = :status ORDER BY s.createdAt DESC")
    List<Supply> findActiveSupplies(@Param("status") PostStatus status, Pageable pageable);

    /**
     * 根据关键词搜索供给
     */
    @Query("SELECT s FROM Supply s WHERE s.deleted = 0 AND (s.title LIKE %:keyword% OR s.content LIKE %:keyword%)")
    List<Supply> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 增加浏览计数
     */
    @Modifying
    @Query("UPDATE Supply s SET s.viewCount = s.viewCount + 1 WHERE s.id = :id")
    int incrementViewCount(@Param("id") Integer id);

    /**
     * 统计用户的供给数量
     */
    long countByUserIdAndDeleted(Integer userId, Integer deleted);

    /**
     * 分页查询未删除的供给
     */
    Page<Supply> findByDeleted(Integer deleted, Pageable pageable);

    /**
     * 分页查询指定分类的未删除供给
     */
    Page<Supply> findByCategoryAndDeleted(String category, Integer deleted, Pageable pageable);

    /**
     * 分页查询指定状态的未删除供给
     */
    Page<Supply> findByStatusAndDeleted(PostStatus status, Integer deleted, Pageable pageable);

    /**
     * 分页查询指定分类和状态的未删除供给
     */
    Page<Supply> findByCategoryAndStatusAndDeleted(String category, PostStatus status, Integer deleted, Pageable pageable);

    /**
     * 综合搜索供给（支持分类、学院、地区、年份、关键词筛选）
     */
    @Query("SELECT s FROM Supply s JOIN User u ON s.userId = u.id " +
           "WHERE s.deleted = :deleted AND s.status = :status " +
           "AND (:category IS NULL OR :category = '' OR s.category = :category) " +
           "AND (:college IS NULL OR :college = '' OR u.college = :college) " +
           "AND (:location IS NULL OR :location = '' OR s.location = :location) " +
           "AND (:year IS NULL OR u.graduationYear = :year) " +
           "AND (:keyword IS NULL OR :keyword = '' OR s.title LIKE %:keyword% OR s.content LIKE %:keyword%)")
    Page<Supply> searchSupplies(
            @Param("category") String category,
            @Param("college") String college,
            @Param("location") String location,
            @Param("year") Integer year,
            @Param("keyword") String keyword,
            @Param("status") PostStatus status,
            @Param("deleted") Integer deleted,
            Pageable pageable);

    /**
     * 分页查询热门供给（按浏览量排序，只查询已发布的帖子）
     */
    @Query("SELECT s FROM Supply s WHERE s.deleted = 0 AND s.status = :status " +
           "AND (:keyword IS NULL OR :keyword = '' OR s.title LIKE %:keyword% OR s.content LIKE %:keyword%)")
    Page<Supply> findHotSupplies(
            @Param("status") PostStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    /**
     * 统计热门供给数量（只查询已发布的帖子）
     */
    @Query("SELECT COUNT(s) FROM Supply s WHERE s.deleted = 0 AND s.status = :status " +
           "AND (:keyword IS NULL OR :keyword = '' OR s.title LIKE %:keyword% OR s.content LIKE %:keyword%)")
    long countHotSupplies(
            @Param("status") PostStatus status,
            @Param("keyword") String keyword);
}
