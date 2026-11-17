package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.UserDTO;
import com.alumni.dto.VerificationApplyRequest;
import com.alumni.dto.VerificationDTO;
import com.alumni.entity.ContactRequest;
import com.alumni.entity.enums.ContactRequestStatus;
import com.alumni.repository.ContactRequestRepository;
import com.alumni.service.AuthService;
import com.alumni.service.VerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户资料控制器（移动端兼容）
 * 路径：/api/profile/*
 */
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@Slf4j
public class ProfileController {

    private final AuthService authService;
    private final ContactRequestRepository contactRequestRepository;
    private final VerificationService verificationService;

    /**
     * 获取联系历史记录（包括发起的和收到的）
     * GET /api/profile/contact-history
     */
    @GetMapping("/contact-history")
    public ResponseEntity<Result<Map<String, Object>>> getContactHistory(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("获取联系历史: userId={}, status={}, type={}", userId, status, type);
        
        List<ContactRequest> sentRequests;
        List<ContactRequest> receivedRequests;
        
        if (status != null && !status.equals("全部")) {
            ContactRequestStatus requestStatus = ContactRequestStatus.valueOf(status);
            sentRequests = contactRequestRepository.findByRequesterIdAndStatus(userId, requestStatus);
            receivedRequests = contactRequestRepository.findByTargetUserIdAndStatusOrderByCreatedAtDesc(userId, requestStatus);
        } else {
            sentRequests = contactRequestRepository.findByRequesterId(userId);
            receivedRequests = contactRequestRepository.findByTargetUserId(userId);
        }
        
        List<Map<String, Object>> history = new java.util.ArrayList<>();
        
        for (ContactRequest req : sentRequests) {
            Map<String, Object> map = convertToHistoryMap(req);
            map.put("direction", "sent");
            history.add(map);
        }
        
        for (ContactRequest req : receivedRequests) {
            Map<String, Object> map = convertToHistoryMap(req);
            map.put("direction", "received");
            history.add(map);
        }
        
        history.sort((a, b) -> {
            java.time.LocalDateTime timeA = (java.time.LocalDateTime) a.get("createdAt");
            java.time.LocalDateTime timeB = (java.time.LocalDateTime) b.get("createdAt");
            if (timeA == null && timeB == null) return 0;
            if (timeA == null) return 1;
            if (timeB == null) return -1;
            return timeB.compareTo(timeA);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", history);
        result.put("total", history.size());
        result.put("page", page);
        result.put("size", size);
        
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 根据用户ID获取用户信息
     * GET /api/profile/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Result<UserDTO>> getUserById(@PathVariable Long userId) {
        log.info("获取用户信息: userId={}", userId);
        UserDTO user = authService.getUserById(userId);
        return ResponseEntity.ok(Result.success(user));
    }

    /**
     * 更新当前登录用户的信息
     * PUT /api/profile/user
     */
    @PutMapping("/user")
    public ResponseEntity<Result<UserDTO>> updateUser(
            @AuthenticationPrincipal Long userId,
            @RequestBody UserDTO userDTO) {
        log.info("更新用户信息: userId={}", userId);
        UserDTO updatedUser = authService.updateProfile(userId, userDTO);
        return ResponseEntity.ok(Result.success("更新成功", updatedUser));
    }

    /**
     * 提交认证申请
     * POST /api/profile/verify
     */
    @PostMapping("/verify")
    public ResponseEntity<Result<VerificationDTO>> submitVerification(
            @AuthenticationPrincipal Long userId,
            @RequestBody VerificationApplyRequest request) {
        log.info("提交认证申请: userId={}", userId);
        VerificationDTO result = verificationService.applyForVerification(userId, request);
        return ResponseEntity.ok(Result.success("认证申请已提交，请等待审核", result));
    }

    /**
     * 获取认证状态
     * GET /api/profile/verify/status
     */
    @GetMapping("/verify/status")
    public ResponseEntity<Result<VerificationDTO>> getVerificationStatus(
            @AuthenticationPrincipal Long userId) {
        log.info("获取认证状态: userId={}", userId);
        VerificationDTO result = verificationService.getMyVerificationStatus(userId);
        if (result == null) {
            return ResponseEntity.ok(Result.success("未提交认证", null));
        }
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 转换联系请求到历史记录 Map
     */
    private Map<String, Object> convertToHistoryMap(ContactRequest request) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", request.getId());
        map.put("status", request.getStatus() != null ? request.getStatus().name() : null);
        map.put("createdAt", request.getCreatedAt());
        map.put("message", request.getMessage());
        map.put("postId", request.getPostId());
        map.put("postType", request.getPostType());
        map.put("requesterId", request.getRequesterId());
        map.put("targetUserId", request.getTargetUserId());
        
        try {
            UserDTO requester = authService.getUserById(request.getRequesterId());
            if (requester != null) {
                map.put("requesterName", requester.getNickname());
                map.put("requesterAvatar", requester.getAvatar());
            }
        } catch (Exception e) {
            log.warn("获取请求者信息失败: requesterId={}", request.getRequesterId());
        }
        
        try {
            UserDTO targetUser = authService.getUserById(request.getTargetUserId());
            if (targetUser != null) {
                map.put("targetUserName", targetUser.getNickname());
                map.put("targetUserAvatar", targetUser.getAvatar());
            }
        } catch (Exception e) {
            log.warn("获取目标用户信息失败: targetUserId={}", request.getTargetUserId());
        }
        
        return map;
    }
}
