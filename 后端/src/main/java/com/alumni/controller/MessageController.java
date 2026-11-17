package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.ConversationDTO;
import com.alumni.dto.MessageDTO;
import com.alumni.dto.SendMessageRequest;
import com.alumni.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
@Slf4j
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送消息
     * POST /api/messages
     */
    @PostMapping
    public ResponseEntity<Result<MessageDTO>> sendMessage(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody SendMessageRequest request) {
        try {
            MessageDTO message = messageService.sendMessage(userId, request);
            return ResponseEntity.ok(Result.success("消息发送成功", message));
        } catch (IllegalArgumentException e) {
            log.error("发送消息失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(400, e.getMessage()));
        }
    }

    /**
     * 获取会话列表
     * GET /api/messages/conversations
     */
    @GetMapping("/conversations")
    public ResponseEntity<Result<List<ConversationDTO>>> getConversations(
            @AuthenticationPrincipal Long userId) {
        List<ConversationDTO> conversations = messageService.getConversations(userId);
        return ResponseEntity.ok(Result.success(conversations));
    }

    /**
     * 创建/获取会话
     * POST /api/messages/conversations
     */
    @PostMapping("/conversations")
    public ResponseEntity<Result<Map<String, Object>>> getOrCreateConversation(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, Long> request) {
        Long otherUserId = request.get("userId");
        if (otherUserId == null) {
            return ResponseEntity.badRequest().body(Result.error(400, "用户ID不能为空"));
        }

        try {
            var conversation = messageService.getOrCreateConversation(userId, otherUserId);
            Map<String, Object> data = new HashMap<>();
            data.put("id", conversation.getId());
            return ResponseEntity.ok(Result.success("会话创建成功", data));
        } catch (Exception e) {
            log.error("创建会话失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(400, e.getMessage()));
        }
    }

    /**
     * 获取会话消息（分页）
     * GET /api/messages/conversations/{id}
     */
    @GetMapping("/conversations/{id}")
    public ResponseEntity<Result<Page<MessageDTO>>> getConversationMessages(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Page<MessageDTO> messages = messageService.getConversationMessages(userId, id, page, size);
            return ResponseEntity.ok(Result.success(messages));
        } catch (IllegalArgumentException e) {
            log.error("获取会话消息失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(400, e.getMessage()));
        }
    }

    /**
     * 未读消息计数
     * GET /api/messages/unread
     */
    @GetMapping("/unread")
    public ResponseEntity<Result<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal Long userId) {
        log.info("获取未读消息计数: userId={}", userId);
        Long count = messageService.getUnreadCount(userId);
        Map<String, Long> data = new HashMap<>();
        data.put("count", count);
        return ResponseEntity.ok(Result.success(data));
    }

    /**
     * 标记消息为已读
     * PUT /api/messages/conversations/{id}/read
     */
    @PutMapping("/conversations/{id}/read")
    public ResponseEntity<Result<Void>> markAsRead(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        try {
            messageService.markAsRead(userId, id);
            return ResponseEntity.ok(Result.success("已标记为已读"));
        } catch (IllegalArgumentException e) {
            log.error("标记已读失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(400, e.getMessage()));
        }
    }

    /**
     * 获取联系人列表（移动端）
     * GET /api/messages/contacts
     */
    @GetMapping("/contacts")
    public ResponseEntity<Result<List<ConversationDTO>>> getContacts(
            @AuthenticationPrincipal Long userId) {
        List<ConversationDTO> contacts = messageService.getContacts(userId);
        return ResponseEntity.ok(Result.success(contacts));
    }
}
