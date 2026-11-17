package com.alumni.service;

import com.alumni.dto.VerificationApplyRequest;
import com.alumni.dto.VerificationDTO;
import com.alumni.entity.User;
import com.alumni.entity.VerificationRequest;
import com.alumni.entity.enums.UserStatus;
import com.alumni.entity.enums.VerificationStatus;
import com.alumni.repository.UserRepository;
import com.alumni.repository.VerificationRequestRepository;
import com.alumni.websocket.WebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 认证服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationService {

    private final VerificationRequestRepository verificationRequestRepository;
    private final UserRepository userRepository;
    private final WebSocketHandler webSocketHandler;

    /**
     * 用户提交认证申请
     */
    @Transactional
    public VerificationDTO applyForVerification(Long userId, VerificationApplyRequest request) {
        log.info("用户提交认证申请: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (user.getStatus() == UserStatus.verified) {
            throw new RuntimeException("您已经是认证用户");
        }

        List<VerificationRequest> pendingRequests = verificationRequestRepository
                .findByUserIdAndStatus(userId, VerificationStatus.pending);
        if (!pendingRequests.isEmpty()) {
            throw new RuntimeException("您已有待审核的认证申请");
        }

        String imageUrl = request.getEffectiveImageUrl();
        if (imageUrl == null || imageUrl.isEmpty()) {
            throw new RuntimeException("证明图片不能为空");
        }
        
        VerificationRequest verificationRequest = VerificationRequest.builder()
                .userId(userId)
                .idCardImage(imageUrl)
                .status(VerificationStatus.pending)
                .build();

        verificationRequest = verificationRequestRepository.save(verificationRequest);
        log.info("认证申请提交成功: verificationId={}", verificationRequest.getId());

        return convertToDTO(verificationRequest, user);
    }

    /**
     * 获取当前用户的认证状态
     */
    public VerificationDTO getMyVerificationStatus(Long userId) {
        log.info("获取用户认证状态: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        VerificationDTO.UserInfo userInfo = VerificationDTO.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .status(user.getStatus() != null ? user.getStatus().name() : null)
                .build();

        if (user.getStatus() == UserStatus.verified) {
            List<VerificationRequest> approvedRequests = verificationRequestRepository
                    .findByUserIdAndStatus(userId, VerificationStatus.approved);
            if (!approvedRequests.isEmpty()) {
                return convertToDTO(approvedRequests.get(0), user);
            }
            return VerificationDTO.builder()
                    .userId(userId)
                    .user(userInfo)
                    .status(VerificationStatus.approved)
                    .build();
        }

        List<VerificationRequest> requests = verificationRequestRepository
                .findByUserIdOrderByCreatedAtDesc(userId);

        if (requests.isEmpty()) {
            return null;
        }

        return convertToDTO(requests.get(0), user);
    }

    /**
     * 获取用户的认证历史记录
     */
    public List<VerificationDTO> getVerificationHistory(Long userId) {
        log.info("获取用户认证历史: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        List<VerificationRequest> requests = verificationRequestRepository
                .findByUserIdOrderByCreatedAtDesc(userId);

        return requests.stream()
                .map(request -> convertToDTO(request, user))
                .collect(Collectors.toList());
    }

    /**
     * 管理员批准认证
     */
    @Transactional
    public VerificationDTO approveVerification(Long verificationId, Long adminId, String reviewNote) {
        log.info("管理员批准认证: verificationId={}, adminId={}", verificationId, adminId);

        VerificationRequest request = verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new RuntimeException("认证申请不存在"));

        if (request.getStatus() != VerificationStatus.pending) {
            throw new RuntimeException("该认证申请已被处理");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        request.setStatus(VerificationStatus.approved);
        request.setReviewNote(reviewNote);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(adminId);

        user.setStatus(UserStatus.verified);

        verificationRequestRepository.save(request);
        userRepository.save(user);

        log.info("认证批准成功: userId={}", user.getId());

        return convertToDTO(request, user);
    }

    /**
     * 管理员拒绝认证
     */
    @Transactional
    public VerificationDTO rejectVerification(Long verificationId, Long adminId, String reviewNote) {
        log.info("管理员拒绝认证: verificationId={}, adminId={}", verificationId, adminId);

        VerificationRequest request = verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new RuntimeException("认证申请不存在"));

        // 支持驳回待审核和已通过的认证
        if (request.getStatus() != VerificationStatus.pending && request.getStatus() != VerificationStatus.approved) {
            throw new RuntimeException("该认证申请已被处理");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 如果用户已认证，撤销认证状态
        if (user.getStatus() == UserStatus.verified) {
            user.setStatus(UserStatus.active);
            userRepository.save(user);
            log.info("撤销用户认证状态: userId={}", user.getId());
        }

        request.setStatus(VerificationStatus.rejected);
        request.setReviewNote(reviewNote);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(adminId);

        verificationRequestRepository.save(request);

        log.info("认证拒绝成功: userId={}", user.getId());

        // 发送通知给用户
        sendRejectionNotification(user.getId(), reviewNote);

        return convertToDTO(request, user);
    }

    /**
     * 发送驳回通知给用户
     */
    private void sendRejectionNotification(Long userId, String reviewNote) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "verification_rejected");
            notification.put("title", "认证审核结果通知");
            notification.put("message", "您的校友认证申请已被驳回");
            notification.put("reviewNote", reviewNote != null ? reviewNote : "未提供驳回原因");
            notification.put("timestamp", LocalDateTime.now().toString());
            
            webSocketHandler.pushMessageToUser(userId, notification);
            log.info("已推送认证驳回通知给用户: userId={}", userId);
        } catch (Exception e) {
            log.error("推送认证驳回通知失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    /**
     * 转换为DTO
     */
    private VerificationDTO convertToDTO(VerificationRequest request, User user) {
        String reviewerName = null;
        if (request.getReviewedBy() != null) {
            User reviewer = userRepository.findById(request.getReviewedBy()).orElse(null);
            reviewerName = reviewer != null ? reviewer.getNickname() : null;
        }

        VerificationDTO.UserInfo userInfo = null;
        if (user != null) {
            userInfo = VerificationDTO.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .avatar(user.getAvatar())
                    .status(user.getStatus() != null ? user.getStatus().name() : null)
                    .build();
        }

        return VerificationDTO.builder()
                .id(request.getId())
                .userId(request.getUserId())
                .user(userInfo)
                .status(request.getStatus())
                .idCardImage(request.getIdCardImage())
                .reviewNote(request.getReviewNote())
                .reviewedAt(request.getReviewedAt())
                .reviewedBy(request.getReviewedBy())
                .reviewerName(reviewerName)
                .createdAt(request.getCreatedAt())
                .build();
    }
}
