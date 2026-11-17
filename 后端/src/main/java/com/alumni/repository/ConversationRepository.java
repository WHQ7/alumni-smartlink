package com.alumni.repository;

import com.alumni.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 会话数据访问接口
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    /**
     * 查找两个用户之间的会话
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.user1Id = :userId1 AND c.user2Id = :userId2) OR " +
           "(c.user1Id = :userId2 AND c.user2Id = :userId1)")
    Optional<Conversation> findByUser1IdAndUser2Id(
            @Param("userId1") Long userId1, 
            @Param("userId2") Long userId2);

    /**
     * 查找用户参与的所有会话，按最后消息时间降序排列
     */
    @Query("SELECT c FROM Conversation c WHERE c.user1Id = :userId OR c.user2Id = :userId " +
           "ORDER BY c.lastMessageTime DESC NULLS LAST, c.createdAt DESC")
    List<Conversation> findByUserIdOrderByLastMessageTimeDesc(@Param("userId") Long userId);

    /**
     * 分页查找用户参与的所有会话
     */
    @Query("SELECT c FROM Conversation c WHERE c.user1Id = :userId OR c.user2Id = :userId")
    Page<Conversation> findByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * 检查两个用户之间是否存在会话
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Conversation c WHERE " +
           "(c.user1Id = :userId1 AND c.user2Id = :userId2) OR " +
           "(c.user1Id = :userId2 AND c.user2Id = :userId1)")
    boolean existsByUser1IdAndUser2Id(
            @Param("userId1") Long userId1, 
            @Param("userId2") Long userId2);
}
