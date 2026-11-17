package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.AdminStatsDTO;
import com.alumni.dto.ContactRequestDTO;
import com.alumni.dto.HotProjectDTO;
import com.alumni.dto.UserManagementDTO;
import com.alumni.dto.VerificationDTO;
import com.alumni.dto.VerificationReviewRequest;
import com.alumni.entity.CommunityPost;
import com.alumni.entity.ContactRequest;
import com.alumni.entity.Match;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.Transaction;
import com.alumni.entity.User;
import com.alumni.entity.VerificationRequest;
import com.alumni.entity.enums.ContactRequestStatus;
import com.alumni.repository.ContactRequestRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.UserRepository;
import com.alumni.service.AdminService;
import com.alumni.service.VerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final VerificationService verificationService;
    private final ContactRequestRepository contactRequestRepository;
    private final UserRepository userRepository;
    private final SupplyRepository supplyRepository;
    private final NeedRepository needRepository;

    @GetMapping("/stats")
    public ResponseEntity<Result<AdminStatsDTO>> getStats(@AuthenticationPrincipal Long userId) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        AdminStatsDTO stats = adminService.getStats();
        return ResponseEntity.ok(Result.success(stats));
    }

    @GetMapping("/stats/user-growth")
    public ResponseEntity<Result<AdminStatsDTO.UserGrowthTrend>> getUserGrowthTrend(
            @AuthenticationPrincipal Long userId,
            @RequestParam String start,
            @RequestParam String end) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        AdminStatsDTO.UserGrowthTrend trend = adminService.getUserGrowthTrend(startDate, endDate);
        return ResponseEntity.ok(Result.success(trend));
    }

    @GetMapping("/stats/post-category")
    public ResponseEntity<Result<AdminStatsDTO.PostCategoryStats>> getPostCategoryStats(@AuthenticationPrincipal Long userId) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        AdminStatsDTO.PostCategoryStats stats = adminService.getPostCategoryStats();
        return ResponseEntity.ok(Result.success(stats));
    }

    @GetMapping("/stats/match-trend")
    public ResponseEntity<Result<AdminStatsDTO.MatchTrend>> getMatchTrend(
            @AuthenticationPrincipal Long userId,
            @RequestParam String start,
            @RequestParam String end) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        AdminStatsDTO.MatchTrend trend = adminService.getMatchTrend(startDate, endDate);
        return ResponseEntity.ok(Result.success(trend));
    }

    @GetMapping("/users")
    public ResponseEntity<Result<Page<UserManagementDTO>>> getUsers(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) Integer graduationYear) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        UserManagementDTO.QueryParams params = UserManagementDTO.QueryParams.builder()
                .page(page).size(size).keyword(keyword).status(status)
                .college(college).graduationYear(graduationYear).build();
        Page<UserManagementDTO> users = adminService.getUsers(params);
        return ResponseEntity.ok(Result.success(users));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<Result<UserManagementDTO>> getUserById(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        UserManagementDTO user = adminService.getUserById(id);
        return ResponseEntity.ok(Result.success(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Result<UserManagementDTO>> updateUserStatus(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody UserManagementDTO.StatusUpdateRequest request) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        UserManagementDTO user = adminService.updateUserStatus(id, request.getStatus());
        return ResponseEntity.ok(Result.success(user));
    }

    @GetMapping("/needs")
    public ResponseEntity<Result<Page<Need>>> getNeeds(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<Need> needs = adminService.getNeeds(page, size);
        return ResponseEntity.ok(Result.success(needs));
    }

    @PutMapping("/needs/{id}/status")
    public ResponseEntity<Result<Need>> updateNeedStatus(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id,
            @RequestParam String status) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Need need = adminService.updateNeedStatus(id, status);
        return ResponseEntity.ok(Result.success(need));
    }

    @DeleteMapping("/needs/{id}")
    public ResponseEntity<Result<Void>> deleteNeed(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        adminService.deleteNeed(id);
        return ResponseEntity.ok(Result.success(null));
    }

    @GetMapping("/supplies")
    public ResponseEntity<Result<Page<Supply>>> getSupplies(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<Supply> supplies = adminService.getSupplies(page, size);
        return ResponseEntity.ok(Result.success(supplies));
    }

    @PutMapping("/supplies/{id}/status")
    public ResponseEntity<Result<Supply>> updateSupplyStatus(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id,
            @RequestParam String status) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Supply supply = adminService.updateSupplyStatus(id, status);
        return ResponseEntity.ok(Result.success(supply));
    }

    @DeleteMapping("/supplies/{id}")
    public ResponseEntity<Result<Void>> deleteSupply(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        adminService.deleteSupply(id);
        return ResponseEntity.ok(Result.success(null));
    }

    @GetMapping("/matches")
    public ResponseEntity<Result<Page<Match>>> getMatches(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<Match> matches = adminService.getMatches(page, size);
        return ResponseEntity.ok(Result.success(matches));
    }

    @GetMapping("/transactions")
    public ResponseEntity<Result<Page<Transaction>>> getTransactions(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<Transaction> transactions = adminService.getTransactions(page, size);
        return ResponseEntity.ok(Result.success(transactions));
    }

    @GetMapping("/community/posts")
    public ResponseEntity<Result<Page<CommunityPost>>> getCommunityPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<CommunityPost> posts = adminService.getCommunityPosts(page, size);
        return ResponseEntity.ok(Result.success(posts));
    }

    @DeleteMapping("/community/posts/{id}")
    public ResponseEntity<Result<Void>> deleteCommunityPost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        adminService.deleteCommunityPost(id);
        return ResponseEntity.ok(Result.success(null));
    }

    @GetMapping("/verifications/pending")
    public ResponseEntity<Result<List<VerificationDTO>>> getPendingVerifications(@AuthenticationPrincipal Long userId) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        List<VerificationDTO> verifications = adminService.getPendingVerifications();
        return ResponseEntity.ok(Result.success(verifications));
    }

    @GetMapping("/verifications")
    public ResponseEntity<Result<Page<VerificationDTO>>> getVerifications(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<VerificationDTO> verifications = adminService.getVerifications(page, size, status);
        return ResponseEntity.ok(Result.success(verifications));
    }

    @PostMapping("/verifications/{id}/approve")
    public ResponseEntity<Result<VerificationDTO>> approveVerification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody(required = false) VerificationReviewRequest request) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        try {
            String reviewNote = request != null ? request.getReviewNote() : null;
            VerificationDTO verification = verificationService.approveVerification(id, userId, reviewNote);
            return ResponseEntity.ok(Result.success(verification));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Result.error(e.getMessage()));
        }
    }

    @PostMapping("/verifications/{id}/reject")
    public ResponseEntity<Result<VerificationDTO>> rejectVerification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody(required = false) VerificationReviewRequest request) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        try {
            String reviewNote = request != null ? request.getReviewNote() : null;
            VerificationDTO verification = verificationService.rejectVerification(id, userId, reviewNote);
            return ResponseEntity.ok(Result.success(verification));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Result.error(e.getMessage()));
        }
    }

    @GetMapping("/contact-requests/stats")
    public ResponseEntity<Result<Map<String, Long>>> getContactRequestStats(@AuthenticationPrincipal Long userId) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        List<ContactRequest> allRequests = contactRequestRepository.findAll();
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", (long) allRequests.size());
        stats.put("pending", allRequests.stream().filter(r -> r.getStatus() == ContactRequestStatus.pending).count());
        stats.put("approved", allRequests.stream().filter(r -> r.getStatus() == ContactRequestStatus.approved).count());
        stats.put("rejected", allRequests.stream().filter(r -> r.getStatus() == ContactRequestStatus.rejected).count());
        return ResponseEntity.ok(Result.success(stats));
    }

    @GetMapping("/contact-requests")
    public ResponseEntity<Result<Page<ContactRequestDTO>>> getContactRequests(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Pageable pageable = PageRequest.of(page, size);
        List<ContactRequest> allRequests;
        if (status != null && !status.isEmpty()) {
            ContactRequestStatus requestStatus = ContactRequestStatus.valueOf(status);
            allRequests = contactRequestRepository.findByStatus(requestStatus);
        } else {
            allRequests = contactRequestRepository.findAll();
        }
        List<ContactRequestDTO> dtoList = allRequests.stream()
                .skip(page * size)
                .limit(size)
                .map(this::convertToContactRequestDTO)
                .collect(Collectors.toList());
        Page<ContactRequestDTO> resultPage = new PageImpl<>(dtoList, pageable, allRequests.size());
        return ResponseEntity.ok(Result.success(resultPage));
    }

    private ContactRequestDTO convertToContactRequestDTO(ContactRequest request) {
        User requester = userRepository.findById(request.getRequesterId()).orElse(null);
        User targetUser = userRepository.findById(request.getTargetUserId()).orElse(null);
        String postTitle = getPostTitle(request.getPostId());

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

    private String getPostTitle(Long postId) {
        if (postId == null) return null;
        return supplyRepository.findById(postId.intValue())
                .map(Supply::getTitle)
                .orElseGet(() -> needRepository.findById(postId.intValue())
                        .map(Need::getTitle)
                        .orElse(null));
    }

    @GetMapping("/hot-projects")
    public ResponseEntity<Result<Page<HotProjectDTO>>> getHotProjects(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        // 检查用户是否登录
        if (userId == null) {
            return ResponseEntity.status(401).body(Result.error("未登录"));
        }
        if (!adminService.isAdmin(userId)) {
            return ResponseEntity.status(403).body(Result.error("无权限"));
        }
        Page<HotProjectDTO> hotProjects = adminService.getHotProjects(page, size, type, keyword);
        return ResponseEntity.ok(Result.success(hotProjects));
    }
}
