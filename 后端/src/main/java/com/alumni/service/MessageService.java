package com.alumni.service;

import com.alumni.dto.ConversationDTO;
import com.alumni.dto.MessageDTO;
import com.alumni.dto.SendMessageRequest;
import com.alumni.entity.Conversation;
import com.alumni.entity.Message;
import com.alumni.entity.User;
import com.alumni.repository.ConversationRepository;
import com.alumni.repository.MessageRepository;
import com.alumni.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 消息服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    /**
     * 发送消息
     */
    @Transactional
    public MessageDTO sendMessage(Long senderId, SendMessageRequest request) {
        userRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("发送者不存在"));

        userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new IllegalArgumentException("接收者不存在"));

        // 不能给自己发消息
        if (senderId.equals(request.getReceiverId())) {
            throw new IllegalArgumentException("不能给自己发送消息");
        }

        Conversation conversation;
        if (request.getConversationId() != null) {
            // 使用指定的会话
            conversation = conversationRepository.findById(request.getConversationId())
                    .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
            // 验证发送者是否属于该会话
            if (!conversation.getUser1Id().equals(senderId) && !conversation.getUser2Id().equals(senderId)) {
                throw new IllegalArgumentException("无权访问该会话");
            }
        } else {
            // 查找或创建会话
            conversation = getOrCreateConversation(senderId, request.getReceiverId());
        }

        // 创建消息
        Message message = Message.builder()
                .conversationId(conversation.getId())
                .senderId(senderId)
                .content(request.getContent())
                .isRead(0)
                .build();

        message = messageRepository.save(message);

        // 更新会话的最后消息信息
        conversation.setLastMessage(request.getContent());
        conversation.setLastMessageSenderId(senderId);
        conversation.setLastMessageTime(message.getCreatedAt());
        conversationRepository.save(conversation);

        log.info("消息发送成功: senderId={}, receiverId={}, conversationId={}", 
                senderId, request.getReceiverId(), conversation.getId());

        return convertToDTO(message, senderId);
    }

    /**
     * 获取或创建会话
     */
    @Transactional
    public Conversation getOrCreateConversation(Long userId1, Long userId2) {
        // 查找现有会话
        Optional<Conversation> existingConversation = conversationRepository
                .findByUser1IdAndUser2Id(userId1, userId2);

        if (existingConversation.isPresent()) {
            return existingConversation.get();
        }

        // 创建新会话（确保 user1Id < user2Id 以避免重复）
        Long smallerId = Math.min(userId1, userId2);
        Long largerId = Math.max(userId1, userId2);

        Conversation conversation = Conversation.builder()
                .user1Id(smallerId)
                .user2Id(largerId)
                .build();

        return conversationRepository.save(conversation);
    }

    /**
     * 获取用户的会话列表
     */
    public List<ConversationDTO> getConversations(Long userId) {
        List<Conversation> conversations = conversationRepository
                .findByUserIdOrderByLastMessageTimeDesc(userId);

        return conversations.stream()
                .map(conversation -> convertToConversationDTO(conversation, userId))
                .collect(Collectors.toList());
    }

    /**
     * 获取会话消息（分页）
     */
    public Page<MessageDTO> getConversationMessages(Long userId, Long conversationId, int page, int size) {
        // 验证用户是否有权访问该会话
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));

        if (!conversation.getUser1Id().equals(userId) && !conversation.getUser2Id().equals(userId)) {
            throw new IllegalArgumentException("无权访问该会话");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable);

        return messages.map(message -> convertToDTO(message, userId));
    }

    /**
     * 获取未读消息总数
     */
    public Long getUnreadCount(Long userId) {
        java.math.BigInteger count = messageRepository.countTotalUnreadMessages(userId);
        log.info("获取未读消息总数: userId={}, count={}", userId, count);
        return count != null ? count.longValue() : 0L;
    }

    /**
     * 标记会话消息为已读
     */
    @Transactional
    public void markAsRead(Long userId, Long conversationId) {
        // 验证用户是否有权访问该会话
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));

        if (!conversation.getUser1Id().equals(userId) && !conversation.getUser2Id().equals(userId)) {
            throw new IllegalArgumentException("无权访问该会话");
        }

        messageRepository.markAllAsRead(conversationId, userId);
        log.info("会话消息已标记为已读: userId={}, conversationId={}", userId, conversationId);
    }

    /**
     * 获取联系人列表（移动端使用）
     */
    public List<ConversationDTO> getContacts(Long userId) {
        return getConversations(userId);
    }

    /**
     * 获取会话中的对方用户ID
     */
    public Long getOtherUserId(Conversation conversation, Long currentUserId) {
        if (conversation.getUser1Id().equals(currentUserId)) {
            return conversation.getUser2Id();
        }
        return conversation.getUser1Id();
    }

    /**
     * 转换消息实体为DTO
     */
    private MessageDTO convertToDTO(Message message, Long currentUserId) {
        User sender = userRepository.findById(message.getSenderId()).orElse(null);

        return MessageDTO.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(sender != null ? sender.getNickname() : "未知用户")
                .senderAvatar(sender != null ? sender.getAvatar() : null)
                .content(message.getContent())
                .isRead(message.getIsRead() != null && message.getIsRead() == 1)
                .createdAt(message.getCreatedAt())
                .isMine(message.getSenderId().equals(currentUserId))
                .build();
    }

    /**
     * 转换会话实体为DTO
     */
    private ConversationDTO convertToConversationDTO(Conversation conversation, Long currentUserId) {
        Long otherUserId = getOtherUserId(conversation, currentUserId);
        User otherUser = userRepository.findById(otherUserId).orElse(null);

        java.math.BigInteger unreadCount = messageRepository.countUnreadMessages(conversation.getId(), currentUserId);
        log.info("会话未读消息数: conversationId={}, userId={}, unreadCount={}", conversation.getId(), currentUserId, unreadCount);

        return ConversationDTO.builder()
                .id(conversation.getId())
                .otherUserId(otherUserId)
                .otherUserName(otherUser != null ? otherUser.getNickname() : "未知用户")
                .otherUserAvatar(otherUser != null ? otherUser.getAvatar() : null)
                .lastMessage(conversation.getLastMessage())
                .lastMessageSenderId(conversation.getLastMessageSenderId())
                .lastMessageTime(conversation.getLastMessageTime())
                .unreadCount(unreadCount != null ? unreadCount.longValue() : 0L)
                .createdAt(conversation.getCreatedAt())
                .build();
    }
}
