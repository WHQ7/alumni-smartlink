package com.alumni.service;

import com.alumni.dto.AdminStatsDTO;
import com.alumni.dto.HotProjectDTO;
import com.alumni.dto.UserManagementDTO;
import com.alumni.dto.VerificationDTO;
import com.alumni.entity.CommunityPost;
import com.alumni.entity.Match;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.Transaction;
import com.alumni.entity.User;
import com.alumni.entity.VerificationRequest;
import com.alumni.entity.enums.MatchStatus;
import com.alumni.entity.enums.PostStatus;
import com.alumni.entity.enums.UserStatus;
import com.alumni.entity.enums.VerificationStatus;
import com.alumni.repository.CommunityPostRepository;
import com.alumni.repository.MatchRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.TransactionRepository;
import com.alumni.repository.UserRepository;
import com.alumni.repository.VerificationRequestRepository;
import com.alumni.websocket.WebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 后台管理服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final NeedRepository needRepository;
    private final SupplyRepository supplyRepository;
    private final MatchRepository matchRepository;
    private final TransactionRepository transactionRepository;
    private final CommunityPostRepository communityPostRepository;
    private final VerificationRequestRepository verificationRequestRepository;
    private final WebSocketHandler webSocketHandler;

    // ==================== 统计数据方法 ====================

    /**
     * 获取统计数据
     */
    public AdminStatsDTO getStats() {
        log.info("获取后台统计数据");
        
        AdminStatsDTO.AdminStatsDTOBuilder builder = AdminStatsDTO.builder();
        
        try {
            // 用户统计
            long userCount = userRepository.count();
            builder.totalUsers(userCount);
            
            // 需求统计
            long needCount = needRepository.count();
            builder.totalNeeds(needCount);
            
            // 供给统计
            long supplyCount = supplyRepository.count();
            builder.totalSupplies(supplyCount);
            
            // 帖子总数
            builder.totalPosts(needCount + supplyCount);
            
            // 匹配统计
            long matchCount = matchRepository.count();
            builder.totalMatches(matchCount);
            
            // 成功匹配数
            List<Match> completedMatches = matchRepository.findByStatus(MatchStatus.completed);
            builder.successfulMatches(completedMatches != null ? (long) completedMatches.size() : 0L);
            
            // 交易统计
            long transactionCount = transactionRepository.count();
            builder.totalTransactions(transactionCount);
            
            // 社区帖子统计
            long communityPostCount = communityPostRepository.count();
            builder.totalCommunityPosts(communityPostCount);
            
            // 待审核帖子数
            long pendingPosts = needRepository.findByStatus(PostStatus.pending).size() 
                              + supplyRepository.findByStatus(PostStatus.pending).size();
            builder.pendingPosts(pendingPosts);
            
            // 待审核认证数
            List<VerificationRequest> pendingVerifications = verificationRequestRepository.findByStatus(VerificationStatus.pending);
            builder.pendingVerifications((long) pendingVerifications.size());
            
            builder.timestamp(System.currentTimeMillis());
            
        } catch (Exception e) {
            log.error("获取统计数据失败: {}", e.getMessage(), e);
        }
        
        return builder.build();
    }

    /**
     * 获取用户增长趋势
     */
    public AdminStatsDTO.UserGrowthTrend getUserGrowthTrend(LocalDate start, LocalDate end) {
        log.info("获取用户增长趋势: {} - {}", start, end);
        
        List<String> dates = new ArrayList<>();
        List<Long> dailyNew = new ArrayList<>();
        
        try {
            List<User> users = userRepository.findAll();
            Map<LocalDate, Long> dailyCount = new HashMap<>();
            
            // 初始化日期范围
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                dates.add(date.toString());
                dailyCount.put(date, 0L);
            }
            
            // 统计每日新增用户
            for (User user : users) {
                if (user.getCreatedAt() != null) {
                    LocalDate userDate = user.getCreatedAt().toLocalDate();
                    if (!userDate.isBefore(start) && !userDate.isAfter(end)) {
                        dailyCount.put(userDate, dailyCount.getOrDefault(userDate, 0L) + 1);
                    }
                }
            }
            
            // 构建每日新增数
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                dailyNew.add(dailyCount.getOrDefault(date, 0L));
            }
            
            return AdminStatsDTO.UserGrowthTrend.builder()
                    .dates(dates)
                    .dailyNew(dailyNew)
                    .totalUsers(userRepository.count())
                    .build();
                    
        } catch (Exception e) {
            log.error("获取用户增长趋势失败: {}", e.getMessage(), e);
            return AdminStatsDTO.UserGrowthTrend.builder()
                    .dates(dates)
                    .dailyNew(dailyNew)
                    .totalUsers(0L)
                    .build();
        }
    }

    /**
     * 获取帖子分类统计
     */
    public AdminStatsDTO.PostCategoryStats getPostCategoryStats() {
        log.info("获取帖子分类统计");
        
        try {
            List<Need> needs = needRepository.findAll();
            List<Supply> supplies = supplyRepository.findAll();
            
            // 按类型统计
            Map<String, Long> typeStats = new HashMap<>();
            typeStats.put("demand", (long) needs.size());
            typeStats.put("supply", (long) supplies.size());
            
            // 按状态统计
            Map<String, Long> statusStats = new HashMap<>();
            for (Need need : needs) {
                if (need.getStatus() != null) {
                    statusStats.merge(need.getStatus().name(), 1L, Long::sum);
                }
            }
            for (Supply supply : supplies) {
                if (supply.getStatus() != null) {
                    statusStats.merge(supply.getStatus().name(), 1L, Long::sum);
                }
            }
            
            return AdminStatsDTO.PostCategoryStats.builder()
                    .typeStats(typeStats)
                    .statusStats(statusStats)
                    .totalPosts((long) (needs.size() + supplies.size()))
                    .build();
                    
        } catch (Exception e) {
            log.error("获取帖子分类统计失败: {}", e.getMessage(), e);
            return AdminStatsDTO.PostCategoryStats.builder().build();
        }
    }

    /**
     * 获取匹配趋势
     */
    public AdminStatsDTO.MatchTrend getMatchTrend(LocalDate start, LocalDate end) {
        log.info("获取匹配趋势: {} - {}", start, end);
        
        List<String> dates = new ArrayList<>();
        List<Long> completedCounts = new ArrayList<>();
        List<Long> pendingCounts = new ArrayList<>();
        
        try {
            List<Match> matches = matchRepository.findAll();
            
            // 初始化日期范围
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                dates.add(date.toString());
            }
            
            // 统计每日匹配情况
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                LocalDate finalDate = date;
                
                long completed = matches.stream()
                        .filter(m -> m.getCreatedAt() != null)
                        .filter(m -> m.getCreatedAt().toLocalDate().equals(finalDate))
                        .filter(m -> m.getStatus() == MatchStatus.completed)
                        .count();
                
                long pending = matches.stream()
                        .filter(m -> m.getCreatedAt() != null)
                        .filter(m -> m.getCreatedAt().toLocalDate().equals(finalDate))
                        .filter(m -> m.getStatus() == MatchStatus.pending)
                        .count();
                
                completedCounts.add(completed);
                pendingCounts.add(pending);
            }
            
            return AdminStatsDTO.MatchTrend.builder()
                    .dates(dates)
                    .completed(completedCounts)
                    .pending(pendingCounts)
                    .build();
                    
        } catch (Exception e) {
            log.error("获取匹配趋势失败: {}", e.getMessage(), e);
            return AdminStatsDTO.MatchTrend.builder()
                    .dates(dates)
                    .completed(completedCounts)
                    .pending(pendingCounts)
                    .build();
        }
    }

    // ==================== 用户管理方法 ====================

    /**
     * 获取用户列表（分页）
     */
    public Page<UserManagementDTO> getUsers(UserManagementDTO.QueryParams params) {
        log.info("获取用户列表: keyword={}, college={}, graduationYear={}, status={}", 
                params.getKeyword(), params.getCollege(), params.getGraduationYear(), params.getStatus());
        
        Pageable pageable = PageRequest.of(
                params.getPage() != null ? params.getPage() : 0,
                params.getSize() != null ? params.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        
        Page<User> allUsers = userRepository.findAll(pageable);
        
        // 筛选用户
        List<User> filtered = allUsers.getContent().stream()
                .filter(user -> {
                    // 关键字筛选
                    if (params.getKeyword() != null && !params.getKeyword().isEmpty()) {
                        String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
                        String nickname = user.getNickname() != null ? user.getNickname().toLowerCase() : "";
                        String search = params.getKeyword().toLowerCase();
                        if (!username.contains(search) && !nickname.contains(search)) {
                            return false;
                        }
                    }
                    // 学院筛选
                    if (params.getCollege() != null && !params.getCollege().isEmpty()) {
                        if (!params.getCollege().equals(user.getCollege())) {
                            return false;
                        }
                    }
                    // 毕业年份筛选
                    if (params.getGraduationYear() != null) {
                        if (!params.getGraduationYear().equals(user.getGraduationYear())) {
                            return false;
                        }
                    }
                    // 状态筛选
                    if (params.getStatus() != null && !params.getStatus().isEmpty()) {
                        if (!params.getStatus().equalsIgnoreCase(user.getStatus() != null ? user.getStatus().name() : "")) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
        
        // 转换为DTO
        List<UserManagementDTO> dtoList = filtered.stream()
                .map(this::convertToUserManagementDTO)
                .collect(Collectors.toList());
        
        return new PageImpl<>(dtoList, pageable, filtered.size());
    }

    /**
     * 更新用户状态
     */
    @Transactional
    public UserManagementDTO updateUserStatus(Long id, String status) {
        log.info("更新用户状态: userId={}, status={}", id, status);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        UserStatus oldStatus = user.getStatus();
        UserStatus newStatus = UserStatus.valueOf(status.toLowerCase());
        
        // 检查是否从认证校友变为正常状态
        if (oldStatus == UserStatus.verified && newStatus == UserStatus.active) {
            user.setStatus(newStatus);
            user = userRepository.save(user);
            log.info("用户状态更新成功: userId={}, newStatus={}", id, newStatus);
            
            // 发送认证驳回通知
            sendVerificationRevokedNotification(id);
        } else {
            user.setStatus(newStatus);
            user = userRepository.save(user);
            log.info("用户状态更新成功: userId={}, newStatus={}", id, newStatus);
        }
        
        return convertToUserManagementDTO(user);
    }
    
    /**
     * 发送认证撤销通知给用户
     */
    private void sendVerificationRevokedNotification(Long userId) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "verification_revoked");
            notification.put("title", "校友认证状态变更通知");
            notification.put("message", "您的校友认证已被驳回");
            notification.put("timestamp", LocalDateTime.now().toString());
            
            webSocketHandler.pushMessageToUser(userId, notification);
            log.info("已推送认证撤销通知给用户: userId={}", userId);
        } catch (Exception e) {
            log.error("推送认证撤销通知失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    /**
     * 获取用户详情
     */
    public UserManagementDTO getUserById(Long id) {
        log.info("获取用户详情: userId={}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return convertToUserManagementDTO(user);
    }

    // ==================== 需求管理方法 ====================

    /**
     * 获取需求列表（分页）
     */
    public Page<Need> getNeeds(int page, int size) {
        log.info("获取需求列表: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return needRepository.findAll(pageable);
    }

    /**
     * 更新需求状态
     */
    @Transactional
    public Need updateNeedStatus(Integer id, String status) {
        log.info("更新需求状态: needId={}, status={}", id, status);
        
        Need need = needRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        
        PostStatus newStatus = PostStatus.valueOf(status.toLowerCase());
        need.setStatus(newStatus);
        
        return needRepository.save(need);
    }

    /**
     * 删除需求（软删除）
     */
    @Transactional
    public void deleteNeed(Integer id) {
        log.info("删除需求: needId={}", id);
        
        Need need = needRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        
        need.setDeleted(1);
        need.setDeletedAt(LocalDateTime.now());
        needRepository.save(need);
    }

    // ==================== 供给管理方法 ====================

    /**
     * 获取供给列表（分页）
     */
    public Page<Supply> getSupplies(int page, int size) {
        log.info("获取供给列表: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return supplyRepository.findAll(pageable);
    }

    /**
     * 更新供给状态
     */
    @Transactional
    public Supply updateSupplyStatus(Integer id, String status) {
        log.info("更新供给状态: supplyId={}, status={}", id, status);
        
        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供给不存在"));
        
        PostStatus newStatus = PostStatus.valueOf(status.toLowerCase());
        supply.setStatus(newStatus);
        
        return supplyRepository.save(supply);
    }

    /**
     * 删除供给（软删除）
     */
    @Transactional
    public void deleteSupply(Integer id) {
        log.info("删除供给: supplyId={}", id);
        
        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供给不存在"));
        
        supply.setDeleted(1);
        supply.setDeletedAt(LocalDateTime.now());
        supplyRepository.save(supply);
    }

    // ==================== 匹配记录管理方法 ====================

    /**
     * 获取匹配记录列表（分页）
     */
    public Page<Match> getMatches(int page, int size) {
        log.info("获取匹配记录列表: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return matchRepository.findAll(pageable);
    }

    // ==================== 交易管理方法 ====================

    /**
     * 获取交易列表（分页）
     */
    public Page<Transaction> getTransactions(int page, int size) {
        log.info("获取交易列表: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return transactionRepository.findAll(pageable);
    }

    // ==================== 社区管理方法 ====================

    /**
     * 获取社区帖子列表（分页）
     */
    public Page<CommunityPost> getCommunityPosts(int page, int size) {
        log.info("获取社区帖子列表: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return communityPostRepository.findAll(pageable);
    }

    /**
     * 删除社区帖子（软删除）
     */
    @Transactional
    public void deleteCommunityPost(Long id) {
        log.info("删除社区帖子: postId={}", id);
        
        CommunityPost post = communityPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));
        
        post.setDeleted(true);
        communityPostRepository.save(post);
    }

    // ==================== 认证审核方法 ====================

    /**
     * 获取待审核认证列表
     */
    public List<VerificationDTO> getPendingVerifications() {
        log.info("获取待审核认证列表");
        List<VerificationRequest> requests = verificationRequestRepository.findByStatus(VerificationStatus.pending);
        return requests.stream()
                .map(this::convertToVerificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有认证申请列表（分页）
     */
    public Page<VerificationDTO> getVerifications(int page, int size, String status) {
        log.info("获取认证申请列表: page={}, size={}, status={}", page, size, status);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        List<VerificationRequest> requests;
        if (status != null && !status.isEmpty()) {
            VerificationStatus verificationStatus = VerificationStatus.valueOf(status.toLowerCase());
            requests = verificationRequestRepository.findByStatus(verificationStatus);
        } else {
            requests = verificationRequestRepository.findAll();
        }
        
        List<VerificationDTO> dtoList = requests.stream()
                .map(this::convertToVerificationDTO)
                .collect(Collectors.toList());
        
        return new PageImpl<>(dtoList, pageable, requests.size());
    }

    /**
     * 批准认证
     */
    @Transactional
    public VerificationRequest approveVerification(Long id) {
        log.info("批准认证: verificationId={}", id);
        
        VerificationRequest request = verificationRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("认证申请不存在"));
        
        request.setStatus(VerificationStatus.approved);
        
        // 更新用户状态为已认证
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setStatus(UserStatus.verified);
        userRepository.save(user);
        
        return verificationRequestRepository.save(request);
    }

    /**
     * 拒绝认证
     */
    @Transactional
    public VerificationRequest rejectVerification(Long id) {
        log.info("拒绝认证: verificationId={}", id);
        
        VerificationRequest request = verificationRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("认证申请不存在"));
        
        request.setStatus(VerificationStatus.rejected);
        
        return verificationRequestRepository.save(request);
    }

    // ==================== 辅助方法 ====================

    /**
     * 将 User 实体转换为 UserManagementDTO
     */
    private UserManagementDTO convertToUserManagementDTO(User user) {
        // 获取用户的需求数量
        int needCount = (int) needRepository.countByUserIdAndDeleted(user.getId().intValue(), 0);
        
        // 获取用户的供给数量
        int supplyCount = (int) supplyRepository.countByUserIdAndDeleted(user.getId().intValue(), 0);
        
        // 检查用户是否已认证
        boolean verified = user.getStatus() == UserStatus.verified;
        
        return UserManagementDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .studentId(user.getStudentId())
                .college(user.getCollege())
                .major(user.getMajor())
                .graduationYear(user.getGraduationYear())
                .company(user.getCompany())
                .position(user.getPosition())
                .location(user.getLocation())
                .status(user.getStatus() != null ? user.getStatus().name() : UserStatus.active.name())
                .role(user.getRole())
                .verified(verified)
                .needCount(needCount)
                .supplyCount(supplyCount)
                .skills(user.getSkillList())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * 检查用户是否为管理员
     */
    public boolean isAdmin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }

    /**
     * 将 VerificationRequest 转换为 VerificationDTO
     */
    private VerificationDTO convertToVerificationDTO(VerificationRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);
        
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
                .createdAt(request.getCreatedAt())
                .build();
    }

    // ==================== 热门项目方法 ====================

    /**
     * 获取热门项目列表（按浏览量排序）
     * 使用数据库分页，只查询已发布的帖子
     */
    public Page<HotProjectDTO> getHotProjects(int page, int size, String type, String keyword) {
        log.info("获取热门项目列表: page={}, size={}, type={}, keyword={}", page, size, type, keyword);
        
        try {
            // 创建分页请求，按浏览量降序排序
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "viewCount"));
            
            // 处理空字符串
            String effectiveKeyword = (keyword != null && keyword.trim().isEmpty()) ? null : keyword;
            
            // 根据类型分别查询
            if ("need".equalsIgnoreCase(type)) {
                // 只查询需求
                Page<Need> needPage = needRepository.findHotNeeds(PostStatus.published, effectiveKeyword, pageable);
                List<HotProjectDTO> dtoList = needPage.getContent().stream()
                        .map(this::convertNeedToHotProjectDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(dtoList, pageable, needPage.getTotalElements());
            } else if ("supply".equalsIgnoreCase(type)) {
                // 只查询供给
                Page<Supply> supplyPage = supplyRepository.findHotSupplies(PostStatus.published, effectiveKeyword, pageable);
                List<HotProjectDTO> dtoList = supplyPage.getContent().stream()
                        .map(this::convertSupplyToHotProjectDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(dtoList, pageable, supplyPage.getTotalElements());
            } else {
                // 查询所有类型：分别查询需求和供给，然后合并排序
                return getHotProjectsAllTypes(page, size, effectiveKeyword, pageable);
            }
        } catch (Exception e) {
            log.error("获取热门项目列表失败: {}", e.getMessage(), e);
            // 返回空结果而不是抛出异常
            return new PageImpl<>(new ArrayList<>(), PageRequest.of(page, size), 0);
        }
    }

    /**
     * 获取所有类型的热门项目（合并需求和供给）
     * 由于需要合并两种类型的数据，这里采用优化策略：
     * 1. 先获取总数用于计算总页数
     * 2. 查询足够数量的数据进行合并排序
     */
    private Page<HotProjectDTO> getHotProjectsAllTypes(int page, int size, String keyword, Pageable pageable) {
        // 获取总数
        long needCount = needRepository.countHotNeeds(PostStatus.published, keyword);
        long supplyCount = supplyRepository.countHotSupplies(PostStatus.published, keyword);
        long totalElements = needCount + supplyCount;
        
        if (totalElements == 0) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0);
        }
        
        // 为了确保分页正确，需要查询足够多的数据
        // 策略：查询当前页及之后可能需要的数据量
        // 由于需要合并两种类型，我们需要查询比实际需要更多的数据
        int fetchSize = Math.min((page + 2) * size, (int) totalElements);
        Pageable fetchPageable = PageRequest.of(0, fetchSize, Sort.by(Sort.Direction.DESC, "viewCount"));
        
        // 分别查询需求和供给
        List<HotProjectDTO> allProjects = new ArrayList<>();
        
        if (needCount > 0) {
            Page<Need> needPage = needRepository.findHotNeeds(PostStatus.published, keyword, fetchPageable);
            needPage.getContent().stream()
                    .map(this::convertNeedToHotProjectDTO)
                    .forEach(allProjects::add);
        }
        
        if (supplyCount > 0) {
            Page<Supply> supplyPage = supplyRepository.findHotSupplies(PostStatus.published, keyword, fetchPageable);
            supplyPage.getContent().stream()
                    .map(this::convertSupplyToHotProjectDTO)
                    .forEach(allProjects::add);
        }
        
        // 按浏览量降序排序
        allProjects.sort((a, b) -> {
            int viewCountA = a.getViewCount() != null ? a.getViewCount() : 0;
            int viewCountB = b.getViewCount() != null ? b.getViewCount() : 0;
            return Integer.compare(viewCountB, viewCountA);
        });
        
        // 分页
        int start = page * size;
        int end = Math.min(start + size, allProjects.size());
        List<HotProjectDTO> pagedList = start < allProjects.size() 
                ? allProjects.subList(start, end) 
                : new ArrayList<>();
        
        return new PageImpl<>(pagedList, pageable, totalElements);
    }

    /**
     * 将 Need 转换为 HotProjectDTO
     */
    private HotProjectDTO convertNeedToHotProjectDTO(Need need) {
        User user = userRepository.findById(need.getUserId().longValue()).orElse(null);
        
        return HotProjectDTO.builder()
                .id(need.getId())
                .type("need")
                .title(need.getTitle())
                .content(need.getContent())
                .category(need.getCategory())
                .status(need.getStatus() != null ? need.getStatus().name() : null)
                .viewCount(need.getViewCount())
                .userId(need.getUserId().longValue())
                .userNickname(user != null ? user.getNickname() : null)
                .userCollege(user != null ? user.getCollege() : null)
                .userAvatar(user != null ? user.getAvatar() : null)
                .createdAt(need.getCreatedAt())
                .build();
    }

    /**
     * 将 Supply 转换为 HotProjectDTO
     */
    private HotProjectDTO convertSupplyToHotProjectDTO(Supply supply) {
        User user = userRepository.findById(supply.getUserId().longValue()).orElse(null);
        
        return HotProjectDTO.builder()
                .id(supply.getId())
                .type("supply")
                .title(supply.getTitle())
                .content(supply.getContent())
                .category(supply.getCategory())
                .status(supply.getStatus() != null ? supply.getStatus().name() : null)
                .viewCount(supply.getViewCount())
                .userId(supply.getUserId().longValue())
                .userNickname(user != null ? user.getNickname() : null)
                .userCollege(user != null ? user.getCollege() : null)
                .userAvatar(user != null ? user.getAvatar() : null)
                .createdAt(supply.getCreatedAt())
                .build();
    }
}
