package com.alumni.repository;

import com.alumni.entity.ContactRequest;
import com.alumni.entity.enums.ContactRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 联系申请数据访问接口
 */
@Repository
public interface ContactRequestRepository extends JpaRepository<ContactRequest, Long> {

    /**
     * 根据申请者ID查找申请列表
     */
    List<ContactRequest> findByRequesterId(Long requesterId);

    /**
     * 根据申请者ID查找申请列表，按创建时间倒序
     */
    List<ContactRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    /**
     * 根据目标用户ID查找申请列表
     */
    List<ContactRequest> findByTargetUserId(Long targetUserId);

    /**
     * 根据目标用户ID查找申请列表，按创建时间倒序
     */
    List<ContactRequest> findByTargetUserIdOrderByCreatedAtDesc(Long targetUserId);

    /**
     * 根据目标用户ID和状态查找申请列表
     */
    List<ContactRequest> findByTargetUserIdAndStatusOrderByCreatedAtDesc(Long targetUserId, ContactRequestStatus status);

    /**
     * 根据申请者ID和状态查找申请列表
     */
    List<ContactRequest> findByRequesterIdAndStatus(Long requesterId, ContactRequestStatus status);

    /**
     * 根据状态查找申请列表
     */
    List<ContactRequest> findByStatus(ContactRequestStatus status);

    /**
     * 根据申请者、目标用户和帖子查找申请记录
     */
    Optional<ContactRequest> findByRequesterIdAndTargetUserIdAndPostId(Long requesterId, Long targetUserId, Long postId);

    /**
     * 根据申请者和目标用户查找申请记录（不限定帖子）
     */
    Optional<ContactRequest> findByRequesterIdAndTargetUserId(Long requesterId, Long targetUserId);

    /**
     * 检查两个用户之间是否存在已批准的联系请求
     */
    @Query("SELECT CASE WHEN COUNT(cr) > 0 THEN true ELSE false END FROM ContactRequest cr " +
           "WHERE ((cr.requesterId = :user1 AND cr.targetUserId = :user2) OR " +
           "(cr.requesterId = :user2 AND cr.targetUserId = :user1)) " +
           "AND cr.status = 'approved'")
    boolean existsApprovedRequest(@Param("user1") Long user1, @Param("user2") Long user2);

    /**
     * 检查用户对特定帖子是否有联系权限
     */
    @Query("SELECT CASE WHEN COUNT(cr) > 0 THEN true ELSE false END FROM ContactRequest cr " +
           "WHERE cr.postId = :postId AND cr.requesterId = :userId AND cr.status = 'approved'")
    boolean existsApprovedRequestForPost(@Param("postId") Long postId, @Param("userId") Long userId);

    /**
     * 统计用户待处理的请求数量
     */
    long countByTargetUserIdAndStatus(Long targetUserId, ContactRequestStatus status);

    @Query("SELECT cr FROM ContactRequest cr " +
           "WHERE (cr.requesterId = :userId OR cr.targetUserId = :userId) " +
           "AND cr.status = 'approved' " +
           "ORDER BY cr.createdAt DESC")
    List<ContactRequest> findApprovedContacts(@Param("userId") Long userId);
}
