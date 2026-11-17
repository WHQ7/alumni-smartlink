package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.VerificationApplyRequest;
import com.alumni.dto.VerificationDTO;
import com.alumni.dto.VerificationReviewRequest;
import com.alumni.service.AdminService;
import com.alumni.service.VerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 认证控制器（用户端）
 */
@RestController
@RequestMapping("/verifications")
@RequiredArgsConstructor
@Slf4j
public class VerificationController {

    private final VerificationService verificationService;
    private final AdminService adminService;

    /**
     * 用户提交认证申请
     */
    @PostMapping
    public ResponseEntity<Result<VerificationDTO>> applyForVerification(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody VerificationApplyRequest request) {
        log.info("用户提交认证申请: userId={}", userId);
        try {
            VerificationDTO result = verificationService.applyForVerification(userId, request);
            return ResponseEntity.ok(Result.success(result));
        } catch (RuntimeException e) {
            log.error("认证申请失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(e.getMessage()));
        }
    }

    /**
     * 获取当前用户的认证状态
     */
    @GetMapping("/my")
    public ResponseEntity<Result<VerificationDTO>> getMyVerificationStatus(
            @AuthenticationPrincipal Long userId) {
        log.info("获取用户认证状态: userId={}", userId);
        VerificationDTO result = verificationService.getMyVerificationStatus(userId);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取用户的认证历史记录
     */
    @GetMapping("/history")
    public ResponseEntity<Result<List<VerificationDTO>>> getVerificationHistory(
            @AuthenticationPrincipal Long userId) {
        log.info("获取用户认证历史: userId={}", userId);
        List<VerificationDTO> result = verificationService.getVerificationHistory(userId);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 管理员批准认证
     */
    @PostMapping("/admin/{id}/approve")
    public ResponseEntity<Result<VerificationDTO>> approveVerification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody(required = false) VerificationReviewRequest request) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        log.info("管理员批准认证: verificationId={}, adminId={}", id, userId);
        try {
            String reviewNote = request != null ? request.getReviewNote() : null;
            VerificationDTO result = verificationService.approveVerification(id, userId, reviewNote);
            return ResponseEntity.ok(Result.success(result));
        } catch (RuntimeException e) {
            log.error("批准认证失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(e.getMessage()));
        }
    }

    /**
     * 管理员拒绝认证
     */
    @PostMapping("/admin/{id}/reject")
    public ResponseEntity<Result<VerificationDTO>> rejectVerification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody(required = false) VerificationReviewRequest request) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        log.info("管理员拒绝认证: verificationId={}, adminId={}", id, userId);
        try {
            String reviewNote = request != null ? request.getReviewNote() : null;
            VerificationDTO result = verificationService.rejectVerification(id, userId, reviewNote);
            return ResponseEntity.ok(Result.success(result));
        } catch (RuntimeException e) {
            log.error("拒绝认证失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Result.error(e.getMessage()));
        }
    }
}
