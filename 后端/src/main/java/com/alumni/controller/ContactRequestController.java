package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.ContactDTO;
import com.alumni.dto.ContactRequestCreateRequest;
import com.alumni.dto.ContactRequestDTO;
import com.alumni.service.ContactRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contact-requests")
@RequiredArgsConstructor
@Slf4j
public class ContactRequestController {

    private final ContactRequestService contactRequestService;

    @PostMapping
    public ResponseEntity<Result<ContactRequestDTO>> createRequest(
            @AuthenticationPrincipal Long userId,
            @RequestBody ContactRequestCreateRequest request) {
        log.info("创建联系请求: requesterId={}, targetUserId={}", userId, request.getTargetUserId());
        ContactRequestDTO result = contactRequestService.createRequest(userId, request);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/received")
    public ResponseEntity<Result<List<ContactRequestDTO>>> getReceivedRequests(@AuthenticationPrincipal Long userId) {
        log.info("获取收到的联系请求: userId={}", userId);
        List<ContactRequestDTO> requests = contactRequestService.getReceivedRequests(userId);
        return ResponseEntity.ok(Result.success(requests));
    }

    @GetMapping("/sent")
    public ResponseEntity<Result<List<ContactRequestDTO>>> getSentRequests(@AuthenticationPrincipal Long userId) {
        log.info("获取发送的联系请求: userId={}", userId);
        List<ContactRequestDTO> requests = contactRequestService.getSentRequests(userId);
        return ResponseEntity.ok(Result.success(requests));
    }

    @GetMapping("/pending")
    public ResponseEntity<Result<List<ContactRequestDTO>>> getPendingRequests(@AuthenticationPrincipal Long userId) {
        log.info("获取待处理的联系请求: userId={}", userId);
        List<ContactRequestDTO> requests = contactRequestService.getPendingRequests(userId);
        return ResponseEntity.ok(Result.success(requests));
    }

    @GetMapping("/pending-count")
    public ResponseEntity<Result<Long>> getPendingRequestCount(@AuthenticationPrincipal Long userId) {
        log.info("获取待处理联系请求数量: userId={}", userId);
        long count = contactRequestService.getPendingCount(userId);
        return ResponseEntity.ok(Result.success(count));
    }

    @GetMapping("/contacts")
    public ResponseEntity<Result<List<ContactDTO>>> getContacts(@AuthenticationPrincipal Long userId) {
        log.info("获取好友列表: userId={}", userId);
        List<ContactDTO> contacts = contactRequestService.getContacts(userId);
        return ResponseEntity.ok(Result.success(contacts));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Result<ContactRequestDTO>> approveRequest(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("批准联系请求: requestId={}, userId={}", id, userId);
        ContactRequestDTO result = contactRequestService.approveRequest(userId, id);
        return ResponseEntity.ok(Result.success(result));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<Result<ContactRequestDTO>> rejectRequest(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("拒绝联系请求: requestId={}, userId={}", id, userId);
        ContactRequestDTO result = contactRequestService.rejectRequest(userId, id);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/check")
    public ResponseEntity<Result<?>> checkContactPermission(
            @AuthenticationPrincipal Long userId,
            @RequestParam Long postId,
            @RequestParam(required = false) String postType) {
        log.info("检查联系权限: userId={}, postId={}, postType={}", userId, postId, postType);
        
        boolean hasPermission = contactRequestService.checkContactPermission(userId, postId);
        ContactRequestDTO existingRequest = contactRequestService.getExistingRequest(userId, postId, postType);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("hasPermission", hasPermission);
        result.put("existingRequest", existingRequest);
        
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/check-user")
    public ResponseEntity<Result<Boolean>> checkUserContactPermission(
            @AuthenticationPrincipal Long userId,
            @RequestParam Long targetUserId) {
        log.info("检查用户联系权限: userId={}, targetUserId={}", userId, targetUserId);
        boolean hasPermission = contactRequestService.checkUserPermission(userId, targetUserId);
        return ResponseEntity.ok(Result.success(hasPermission));
    }
}
