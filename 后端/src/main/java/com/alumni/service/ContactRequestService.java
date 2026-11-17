package com.alumni.service;

import com.alumni.dto.ContactDTO;
import com.alumni.dto.ContactRequestCreateRequest;
import com.alumni.dto.ContactRequestDTO;
import com.alumni.entity.ContactRequest;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.User;
import com.alumni.entity.enums.ContactRequestStatus;
import com.alumni.repository.ContactRequestRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.UserRepository;
import com.alumni.websocket.WebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 联系请求服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContactRequestService {

    private final ContactRequestRepository contactRequestRepository;
    private final UserRepository userRepository;
    private final SupplyRepository supplyRepository;
    private final NeedRepository needRepository;
    private final WebSocketHandler webSocketHandler;

    /**
     * 发起联系请求
     */
    @Transactional
    public ContactRequestDTO createRequest(Long requesterId, ContactRequestCreateRequest request) {
        // 验证请求者
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("请求者不存在"));

        // 获取目标用户ID：优先使用传入的targetUserId，否则从帖子获取
        Long targetUserId = request.getTargetUserId();
        if (targetUserId == null && request.getPostId() != null) {
            targetUserId = getPostPublisherId(request.getPostId(), request.getPostType());
        }
        
        if (targetUserId == null) {
            throw new IllegalArgumentException("无法确定目标用户，请提供targetUserId或postId");
        }

        // 验证目标用户
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("目标用户不存在"));

        // 不能向自己发起请求
        if (requesterId.equals(targetUserId)) {
            throw new IllegalArgumentException("不能向自己发起联系请求");
        }

        // 检查是否已存在待处理的请求
        Optional<ContactRequest> existingRequest;
        if (request.getPostId() != null) {
            existingRequest = contactRequestRepository
                    .findByRequesterIdAndTargetUserIdAndPostId(requesterId, targetUserId, request.getPostId());
        } else {
            existingRequest = contactRequestRepository
                    .findByRequesterIdAndTargetUserId(requesterId, targetUserId);
        }

        if (existingRequest.isPresent() && existingRequest.get().getStatus() == ContactRequestStatus.pending) {
            throw new IllegalArgumentException("已存在待处理的联系请求");
        }

        // 检查是否已经是联系人
        if (contactRequestRepository.existsApprovedRequest(requesterId, targetUserId)) {
            throw new IllegalArgumentException("双方已经是联系人");
        }

        // 获取帖子标题（如果有）
        String postTitle = null;
        if (request.getPostId() != null) {
            postTitle = getPostTitle(request.getPostId());
        }

        // 构建消息内容
        String messageContent = buildMessageContent(request);

        // 创建联系请求
        ContactRequest contactRequest = ContactRequest.builder()
                .requesterId(requesterId)
                .targetUserId(targetUserId)
                .postId(request.getPostId())
                .message(messageContent)
                .status(ContactRequestStatus.pending)
                .build();

        contactRequest = contactRequestRepository.save(contactRequest);

        log.info("联系请求创建成功: requesterId={}, targetUserId={}, postId={}",
                requesterId, targetUserId, request.getPostId());

        ContactRequestDTO resultDTO = convertToDTO(contactRequest, requester, targetUser, postTitle);

        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "contact_request");
        notification.put("data", resultDTO);
        webSocketHandler.pushMessageToUser(targetUserId, notification);
        log.info("已推送联系请求通知给目标用户: targetUserId={}", targetUserId);

        return resultDTO;
    }

    /**
     * 获取收到的请求
     */
    public List<ContactRequestDTO> getReceivedRequests(Long userId) {
        List<ContactRequest> requests = contactRequestRepository.findByTargetUserIdOrderByCreatedAtDesc(userId);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取发出的请求
     */
    public List<ContactRequestDTO> getSentRequests(Long userId) {
        List<ContactRequest> requests = contactRequestRepository.findByRequesterIdOrderByCreatedAtDesc(userId);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取待处理的请求
     */
    public List<ContactRequestDTO> getPendingRequests(Long userId) {
        List<ContactRequest> requests = contactRequestRepository
                .findByTargetUserIdAndStatusOrderByCreatedAtDesc(userId, ContactRequestStatus.pending);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 批准请求
     */
    @Transactional
    public ContactRequestDTO approveRequest(Long userId, Long requestId) {
        ContactRequest request = contactRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("联系请求不存在"));

        // 验证是否是目标用户
        if (!request.getTargetUserId().equals(userId)) {
            throw new IllegalArgumentException("无权处理此请求");
        }

        // 验证状态
        if (request.getStatus() != ContactRequestStatus.pending) {
            throw new IllegalArgumentException("该请求已处理");
        }

        // 更新状态
        request.setStatus(ContactRequestStatus.approved);
        contactRequestRepository.save(request);

        log.info("联系请求已批准: requestId={}, userId={}", requestId, userId);

        ContactRequestDTO resultDTO = convertToDTO(request);

        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "contact_request_approved");
        notification.put("data", resultDTO);
        webSocketHandler.pushMessageToUser(request.getRequesterId(), notification);
        log.info("已推送批准通知给请求者: requesterId={}", request.getRequesterId());

        return resultDTO;
    }

    /**
     * 拒绝请求
     */
    @Transactional
    public ContactRequestDTO rejectRequest(Long userId, Long requestId) {
        ContactRequest request = contactRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("联系请求不存在"));

        // 验证是否是目标用户
        if (!request.getTargetUserId().equals(userId)) {
            throw new IllegalArgumentException("无权处理此请求");
        }

        // 验证状态
        if (request.getStatus() != ContactRequestStatus.pending) {
            throw new IllegalArgumentException("该请求已处理");
        }

        // 更新状态
        request.setStatus(ContactRequestStatus.rejected);
        contactRequestRepository.save(request);

        log.info("联系请求已拒绝: requestId={}, userId={}", requestId, userId);

        ContactRequestDTO resultDTO = convertToDTO(request);

        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "contact_request_rejected");
        notification.put("data", resultDTO);
        webSocketHandler.pushMessageToUser(request.getRequesterId(), notification);
        log.info("已推送拒绝通知给请求者: requesterId={}", request.getRequesterId());

        return resultDTO;
    }

    /**
     * 检查联系权限（是否有权限联系某帖子发布者）
     */
    public boolean checkContactPermission(Long userId, Long postId) {
        // 检查是否有已批准的请求
        return contactRequestRepository.existsApprovedRequestForPost(postId, userId);
    }

    /**
     * 检查用户权限（两个用户之间是否可以联系）
     */
    public boolean checkUserPermission(Long userId, Long targetUserId) {
        // 检查是否有已批准的联系请求
        return contactRequestRepository.existsApprovedRequest(userId, targetUserId);
    }

    /**
     * 获取用户对特定帖子的现有申请
     */
    public ContactRequestDTO getExistingRequest(Long userId, Long postId, String postType) {
        Long publisherId = getPostPublisherId(postId, postType);
        if (publisherId == null) return null;
        
        Optional<ContactRequest> existingRequest = contactRequestRepository
                .findByRequesterIdAndTargetUserIdAndPostId(userId, publisherId, postId);
        
        if (!existingRequest.isPresent()) {
            existingRequest = contactRequestRepository
                    .findByRequesterIdAndTargetUserId(userId, publisherId);
        }
        
        return existingRequest.map(this::convertToDTO).orElse(null);
    }

    /**
     * 获取待处理请求数量
     */
    public long getPendingCount(Long userId) {
        return contactRequestRepository.countByTargetUserIdAndStatus(userId, ContactRequestStatus.pending);
    }

    public List<ContactDTO> getContacts(Long userId) {
        List<ContactRequest> approvedRequests = contactRequestRepository.findApprovedContacts(userId);
        return approvedRequests.stream()
                .map(request -> {
                    Long contactUserId = request.getRequesterId().equals(userId)
                            ? request.getTargetUserId()
                            : request.getRequesterId();
                    User contactUser = userRepository.findById(contactUserId).orElse(null);
                    return ContactDTO.builder()
                            .contactId(contactUserId)
                            .contactName(contactUser != null ? contactUser.getNickname() : "未知用户")
                            .contactAvatar(contactUser != null ? contactUser.getAvatar() : null)
                            .college(contactUser != null ? contactUser.getCollege() : null)
                            .major(contactUser != null ? contactUser.getMajor() : null)
                            .company(contactUser != null ? contactUser.getCompany() : null)
                            .position(contactUser != null ? contactUser.getPosition() : null)
                            .connectedAt(request.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据帖子ID和类型获取发布者ID
     */
    private Long getPostPublisherId(Long postId, String postType) {
        if (postType != null) {
            if ("demand".equalsIgnoreCase(postType)) {
                Optional<Need> need = needRepository.findById(postId.intValue());
                if (need.isPresent()) {
                    return need.get().getUserId().longValue();
                }
            } else if ("supply".equalsIgnoreCase(postType)) {
                Optional<Supply> supply = supplyRepository.findById(postId.intValue());
                if (supply.isPresent()) {
                    return supply.get().getUserId().longValue();
                }
            }
        }
        
        Optional<Supply> supply = supplyRepository.findById(postId.intValue());
        if (supply.isPresent()) {
            return supply.get().getUserId().longValue();
        }

        Optional<Need> need = needRepository.findById(postId.intValue());
        if (need.isPresent()) {
            return need.get().getUserId().longValue();
        }

        return null;
    }

    /**
     * 构建消息内容
     */
    private String buildMessageContent(ContactRequestCreateRequest request) {
        StringBuilder sb = new StringBuilder();
        
        if (request.getReason() != null && !request.getReason().isEmpty()) {
            sb.append("申请理由：").append(request.getReason());
        }
        
        if (request.getSelfIntro() != null && !request.getSelfIntro().isEmpty()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append("自我介绍：").append(request.getSelfIntro());
        }
        
        // 兼容旧的message字段
        if (sb.length() == 0 && request.getMessage() != null && !request.getMessage().isEmpty()) {
            sb.append(request.getMessage());
        }
        
        return sb.length() > 0 ? sb.toString() : null;
    }

    /**
     * 获取帖子标题
     */
    private String getPostTitle(Long postId) {
        // 先尝试从 Supply 获取
        Optional<Supply> supply = supplyRepository.findById(postId.intValue());
        if (supply.isPresent()) {
            return supply.get().getTitle();
        }

        // 再尝试从 Need 获取
        Optional<Need> need = needRepository.findById(postId.intValue());
        if (need.isPresent()) {
            return need.get().getTitle();
        }

        return null;
    }

    /**
     * 转换实体为DTO
     */
    private ContactRequestDTO convertToDTO(ContactRequest request) {
        User requester = userRepository.findById(request.getRequesterId()).orElse(null);
        User targetUser = userRepository.findById(request.getTargetUserId()).orElse(null);
        String postTitle = request.getPostId() != null ? getPostTitle(request.getPostId()) : null;

        return convertToDTO(request, requester, targetUser, postTitle);
    }

    /**
     * 转换实体为DTO（带完整信息）
     */
    private ContactRequestDTO convertToDTO(ContactRequest request, User requester, User targetUser, String postTitle) {
        return ContactRequestDTO.builder()
                .id(request.getId())
                .postId(request.getPostId())
                .postTitle(postTitle)
                .requesterId(request.getRequesterId())
                .requesterName(requester != null ? requester.getNickname() : "未知用户")
                .requesterAvatar(requester != null ? requester.getAvatar() : null)
                .targetUserId(request.getTargetUserId())
                .targetUserName(targetUser != null ? targetUser.getNickname() : "未知用户")
                .message(request.getMessage())
                .status(request.getStatus().name())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
