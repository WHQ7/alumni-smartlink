package com.alumni.websocket;

import com.alumni.dto.MessageDTO;
import com.alumni.dto.SendMessageRequest;
import com.alumni.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 消息处理器
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketHandler extends TextWebSocketHandler {

    private final MessageService messageService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * 存储用户ID与WebSocket会话的映射
     * Key: 用户ID, Value: WebSocket会话
     */
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    /**
     * 存储会话ID与用户ID的映射
     * Key: WebSocket会话ID, Value: 用户ID
     */
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接建立: sessionId={}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到WebSocket消息: {}", payload);

        try {
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String type = (String) data.get("type");

            switch (type) {
                case "auth":
                    handleAuth(session, data);
                    break;
                case "message":
                    handleChatMessage(session, data);
                    break;
                case "heartbeat":
                    handleHeartbeat(session);
                    break;
                default:
                    log.warn("未知的消息类型: {}", type);
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败: {}", e.getMessage());
            sendError(session, "消息处理失败: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = sessionUserMap.remove(session.getId());
        if (userId != null) {
            userSessions.remove(userId);
            log.info("WebSocket连接关闭: userId={}, sessionId={}, status={}", 
                    userId, session.getId(), status);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误: sessionId={}, error={}", session.getId(), exception.getMessage());
    }

    /**
     * 处理认证消息
     */
    private void handleAuth(WebSocketSession session, Map<String, Object> data) throws IOException {
        Long userId = getLong(data, "userId");
        if (userId == null) {
            sendError(session, "认证失败: 缺少userId");
            return;
        }

        // 关闭该用户之前的连接
        WebSocketSession oldSession = userSessions.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            oldSession.close();
            sessionUserMap.remove(oldSession.getId());
        }

        // 注册新连接
        userSessions.put(userId, session);
        sessionUserMap.put(session.getId(), userId);

        log.info("用户认证成功: userId={}, sessionId={}", userId, session.getId());
        sendMessage(session, Map.of(
                "type", "auth_success",
                "message", "认证成功"
        ));
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(WebSocketSession session, Map<String, Object> data) throws IOException {
        Long userId = sessionUserMap.get(session.getId());
        if (userId == null) {
            sendError(session, "请先进行认证");
            return;
        }

        Long receiverId = getLong(data, "receiverId");
        String content = (String) data.get("content");
        Long conversationId = getLong(data, "conversationId");

        if (receiverId == null || content == null || content.trim().isEmpty()) {
            sendError(session, "消息格式错误: 缺少receiverId或content");
            return;
        }

        try {
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverId(receiverId);
            request.setContent(content.trim());
            request.setConversationId(conversationId);

            MessageDTO messageDTO = messageService.sendMessage(userId, request);

            // 发送成功确认给发送者
            sendMessage(session, Map.of(
                    "type", "message_sent",
                    "data", messageDTO
            ));

            // 推送消息给接收者
            pushMessageToUser(receiverId, Map.of(
                    "type", "new_message",
                    "data", messageDTO
            ));

            log.info("消息发送成功: senderId={}, receiverId={}", userId, receiverId);
        } catch (Exception e) {
            log.error("发送消息失败: {}", e.getMessage());
            sendError(session, "发送消息失败: " + e.getMessage());
        }
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(WebSocketSession session) throws IOException {
        sendMessage(session, Map.of(
                "type", "heartbeat",
                "message", "pong"
        ));
    }

    /**
     * 向指定用户推送消息
     */
    public void pushMessageToUser(Long userId, Object message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, message);
                log.debug("消息推送成功: userId={}", userId);
            } catch (IOException e) {
                log.error("消息推送失败: userId={}, error={}", userId, e.getMessage());
            }
        } else {
            log.debug("用户不在线，无法推送消息: userId={}", userId);
        }
    }

    /**
     * 向会话中的两个用户推送消息
     */
    public void pushMessageToConversation(Long conversationId, Long user1Id, Long user2Id, Object message) {
        pushMessageToUser(user1Id, message);
        pushMessageToUser(user2Id, message);
    }

    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, Object message) throws IOException {
        String json = objectMapper.writeValueAsString(message);
        session.sendMessage(new TextMessage(json));
    }

    /**
     * 发送错误消息
     */
    private void sendError(WebSocketSession session, String errorMessage) throws IOException {
        sendMessage(session, Map.of(
                "type", "error",
                "message", errorMessage
        ));
    }

    /**
     * 从Map中获取Long值
     */
    private Long getLong(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 获取在线用户数量
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }
}
