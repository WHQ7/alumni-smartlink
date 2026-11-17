package com.alumni.service;

import com.alumni.dto.NeedCreateRequest;
import com.alumni.dto.NeedDTO;
import com.alumni.dto.NeedUpdateRequest;
import com.alumni.entity.Need;
import com.alumni.entity.User;
import com.alumni.entity.enums.PostStatus;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 需求服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NeedService {

    private final NeedRepository needRepository;
    private final UserRepository userRepository;

    /**
     * 创建需求
     * @param request 创建请求
     * @param userId 当前用户ID
     * @return 需求DTO
     */
    @Transactional
    public NeedDTO createNeed(NeedCreateRequest request, Long userId) {
        Need need = Need.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .tags(request.getTags() != null ? String.join(",", request.getTags()) : null)
                .location(request.getLocation())
                .userId(userId.intValue())
                .budget(request.getBudget())
                .status(PostStatus.published)
                .viewCount(0)
                .deleted(0)
                .expiresAt(request.getExpiresAt())
                .build();

        need = needRepository.save(need);
        log.info("创建需求成功: needId={}, userId={}", need.getId(), userId);

        return convertToDTO(need);
    }

    /**
     * 更新需求
     * @param request 更新请求
     * @param userId 当前用户ID
     * @return 需求DTO
     */
    @Transactional
    public NeedDTO updateNeed(NeedUpdateRequest request, Long userId) {
        Need need = needRepository.findByIdAndDeleted(request.getId(), 0)
                .orElseThrow(() -> new RuntimeException("需求不存在"));

        // 验证是否为需求所有者
        if (!need.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权修改此需求");
        }

        // 更新字段
        if (request.getTitle() != null) {
            need.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            need.setContent(request.getContent());
        }
        if (request.getCategory() != null) {
            need.setCategory(request.getCategory());
        }
        if (request.getTags() != null) {
            need.setTags(String.join(",", request.getTags()));
        }
        if (request.getLocation() != null) {
            need.setLocation(request.getLocation());
        }
        if (request.getBudget() != null) {
            need.setBudget(request.getBudget());
        }
        if (request.getStatus() != null) {
            need.setStatus(PostStatus.valueOf(request.getStatus()));
        }
        if (request.getExpiresAt() != null) {
            need.setExpiresAt(request.getExpiresAt());
        }

        need = needRepository.save(need);
        log.info("更新需求成功: needId={}, userId={}", need.getId(), userId);

        return convertToDTO(need);
    }

    /**
     * 删除需求（软删除）
     * @param id 需求ID
     * @param userId 当前用户ID
     */
    @Transactional
    public void deleteNeed(Integer id, Long userId) {
        Need need = needRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("需求不存在"));

        // 验证是否为需求所有者
        if (!need.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权删除此需求");
        }

        need.setDeleted(1);
        need.setDeletedAt(LocalDateTime.now());
        need.setDeletedBy(userId);
        needRepository.save(need);

        log.info("删除需求成功: needId={}, userId={}", id, userId);
    }

    /**
     * 获取需求列表（分页）
     * @param page 页码
     * @param size 每页大小
     * @param category 分类（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    public Map<String, Object> getNeedList(int page, int size, String category, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Need> needPage;

        PostStatus postStatus = status != null ? PostStatus.valueOf(status) : null;

        if (category != null && postStatus != null) {
            needPage = needRepository.findByCategoryAndStatusAndDeleted(category, postStatus, 0, pageable);
        } else if (category != null) {
            needPage = needRepository.findByCategoryAndDeleted(category, 0, pageable);
        } else if (postStatus != null) {
            needPage = needRepository.findByStatusAndDeleted(postStatus, 0, pageable);
        } else {
            needPage = needRepository.findByDeleted(0, pageable);
        }

        List<NeedDTO> needs = needPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", needs);
        result.put("total", needPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取用户的需求列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getUserNeedList(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Need> needPage = needRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);

        List<NeedDTO> needs = needPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", needs);
        result.put("total", needPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取需求详情
     * @param id 需求ID
     * @return 需求DTO
     */
    @Transactional
    public NeedDTO getNeedById(Integer id) {
        Need need = needRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("需求不存在"));

        // 增加浏览计数
        needRepository.incrementViewCount(id);

        return convertToDTO(need);
    }

    /**
     * 更新需求状态
     * @param id 需求ID
     * @param status 新状态
     * @param userId 当前用户ID
     * @return 需求DTO
     */
    @Transactional
    public NeedDTO updateStatus(Integer id, String status, Long userId) {
        Need need = needRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("需求不存在"));

        // 验证是否为需求所有者
        if (!need.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权修改此需求状态");
        }

        need.setStatus(PostStatus.valueOf(status));
        need = needRepository.save(need);

        log.info("更新需求状态成功: needId={}, status={}, userId={}", id, status, userId);

        return convertToDTO(need);
    }

    /**
     * 将 Need 实体转换为 NeedDTO
     * @param need 需求实体
     * @return 需求DTO
     */
    private NeedDTO convertToDTO(Need need) {
        NeedDTO dto = new NeedDTO();
        dto.setId(need.getId());
        dto.setTitle(need.getTitle());
        dto.setContent(need.getContent());
        dto.setCategory(need.getCategory());
        dto.setTags(need.getTagList());
        dto.setAiKeywords(need.getAiKeywordList());
        dto.setLocation(need.getLocation());
        dto.setUserId(need.getUserId());
        dto.setBudget(need.getBudget());
        dto.setStatus(need.getStatus() != null ? need.getStatus().name() : null);
        dto.setViewCount(need.getViewCount());
        dto.setExpiresAt(need.getExpiresAt());
        dto.setCreatedAt(need.getCreatedAt());
        dto.setUpdatedAt(need.getUpdatedAt());

        // 获取用户信息
        if (need.getUserId() != null) {
            userRepository.findById(need.getUserId().longValue()).ifPresent(user -> {
                dto.setUserNickname(user.getNickname());
                dto.setUserAvatar(user.getAvatar());
                dto.setUserStatus(user.getStatus() != null ? user.getStatus().name() : null);
                dto.setUserVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            });
        }

        return dto;
    }
}
