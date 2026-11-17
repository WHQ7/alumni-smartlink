package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDTO {

    /**
     * 会话ID
     */
    private Long id;

    /**
     * 对方用户ID
     */
    private Long otherUserId;

    /**
     * 对方用户名
     */
    private String otherUserName;

    /**
     * 对方头像
     */
    private String otherUserAvatar;

    /**
     * 最后一条消息内容
     */
    private String lastMessage;

    /**
     * 最后一条消息发送者ID
     */
    private Long lastMessageSenderId;

    /**
     * 最后一条消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 未读消息数
     */
    private Long unreadCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
