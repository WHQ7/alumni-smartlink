package com.alumni.repository;

import com.alumni.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;

/**
 * 消息数据访问接口
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * 根据会话ID查找消息列表，按创建时间降序排列
     */
    List<Message> findByConversationIdOrderByCreatedAtDesc(Long conversationId);

    /**
     * 分页查询会话消息，按创建时间降序排列
     */
    Page<Message> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);

    /**
     * 根据发送者ID查找消息列表
     */
    List<Message> findBySenderId(Long senderId);

    /**
     * 统计会话中未读消息数量（排除发送者自己的消息）
     */
    @Query(value = "SELECT COUNT(*) FROM messages WHERE conversation_id = :conversationId AND is_read = 0 AND sender_id != :userId", nativeQuery = true)
    BigInteger countUnreadMessages(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 统计用户所有会话的未读消息总数
     */
    @Query(value = "SELECT COUNT(*) FROM messages m WHERE EXISTS (SELECT 1 FROM conversations c WHERE c.id = m.conversation_id AND (c.user1_id = :userId OR c.user2_id = :userId)) AND m.is_read = 0 AND m.sender_id != :userId", nativeQuery = true)
    BigInteger countTotalUnreadMessages(@Param("userId") Long userId);

    /**
     * 将会话中所有未读消息标记为已读（针对特定用户）
     */
    @Modifying
    @Query(value = "UPDATE messages SET is_read = 1 WHERE conversation_id = :conversationId AND is_read = 0 AND sender_id != :userId", nativeQuery = true)
    int markAllAsRead(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 查找会话中最后一条消息
     */
    @Query("SELECT m FROM Message m WHERE m.conversationId = :conversationId ORDER BY m.createdAt DESC")
    List<Message> findLastMessage(@Param("conversationId") Long conversationId, Pageable pageable);
}
