package com.alumni.service;

import com.alumni.dto.SupplyCreateRequest;
import com.alumni.dto.SupplyDTO;
import com.alumni.dto.SupplyUpdateRequest;
import com.alumni.entity.Supply;
import com.alumni.entity.User;
import com.alumni.entity.enums.PostStatus;
import com.alumni.repository.SupplyRepository;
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
 * 供给服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyService {

    private final SupplyRepository supplyRepository;
    private final UserRepository userRepository;

    /**
     * 创建供给
     * @param request 创建请求
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO createSupply(SupplyCreateRequest request, Long userId) {
        Supply supply = Supply.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .tags(request.getTags())
                .userId(userId.intValue())
                .status(PostStatus.published)
                .viewCount(0)
                .deleted(0)
                .build();

        supply = supplyRepository.save(supply);
        log.info("创建供给成功: supplyId={}, userId={}", supply.getId(), userId);

        return convertToDTO(supply);
    }

    /**
     * 更新供给
     * @param request 更新请求
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO updateSupply(SupplyUpdateRequest request, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(request.getId(), 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 验证是否为供给所有者
        if (!supply.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权修改此供给");
        }

        // 更新字段
        if (request.getTitle() != null) {
            supply.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            supply.setContent(request.getContent());
        }
        if (request.getCategory() != null) {
            supply.setCategory(request.getCategory());
        }
        if (request.getTags() != null) {
            supply.setTags(request.getTags());
        }

        supply = supplyRepository.save(supply);
        log.info("更新供给成功: supplyId={}, userId={}", supply.getId(), userId);

        return convertToDTO(supply);
    }

    /**
     * 删除供给（软删除）
     * @param id 供给ID
     * @param userId 当前用户ID
     */
    @Transactional
    public void deleteSupply(Integer id, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 验证是否为供给所有者
        if (!supply.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权删除此供给");
        }

        supply.setDeleted(1);
        supply.setDeletedAt(LocalDateTime.now());
        supply.setDeletedBy(userId);
        supplyRepository.save(supply);

        log.info("删除供给成功: supplyId={}, userId={}", id, userId);
    }

    /**
     * 获取供给列表（分页）
     * @param page 页码
     * @param size 每页大小
     * @param category 分类（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    public Map<String, Object> getSupplyList(int page, int size, String category, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Supply> supplyPage;

        PostStatus postStatus = status != null ? PostStatus.valueOf(status) : null;

        if (category != null && postStatus != null) {
            supplyPage = supplyRepository.findByCategoryAndStatusAndDeleted(category, postStatus, 0, pageable);
        } else if (category != null) {
            supplyPage = supplyRepository.findByCategoryAndDeleted(category, 0, pageable);
        } else if (postStatus != null) {
            supplyPage = supplyRepository.findByStatusAndDeleted(postStatus, 0, pageable);
        } else {
            supplyPage = supplyRepository.findByDeleted(0, pageable);
        }

        List<SupplyDTO> supplies = supplyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", supplies);
        result.put("total", supplyPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取可用供给列表
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getAvailableSupplyList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Supply> supplyPage = supplyRepository.findByStatusAndDeleted(PostStatus.published, 0, pageable);

        List<SupplyDTO> supplies = supplyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", supplies);
        result.put("total", supplyPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取用户的供给列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getUserSupplyList(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Supply> supplyPage = supplyRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);

        List<SupplyDTO> supplies = supplyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", supplies);
        result.put("total", supplyPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取供给详情
     * @param id 供给ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO getSupplyById(Integer id) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 增加浏览计数
        supplyRepository.incrementViewCount(id);

        return convertToDTO(supply);
    }

    /**
     * 更新供给状态
     * @param id 供给ID
     * @param status 新状态
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO updateStatus(Integer id, String status, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 验证是否为供给所有者
        if (!supply.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权修改此供给状态");
        }

        supply.setStatus(PostStatus.valueOf(status));
        supply = supplyRepository.save(supply);

        log.info("更新供给状态成功: supplyId={}, status={}, userId={}", id, status, userId);

        return convertToDTO(supply);
    }

    /**
     * 接单供给
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO matchSupply(Integer id, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        if (supply.getStatus() != PostStatus.published) {
            throw new RuntimeException("该供给不可接单");
        }

        // 不能接自己的单
        if (supply.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("不能接自己的供给");
        }

        supply.setStatus(PostStatus.in_progress);
        supply.setMatchedUserId(userId.intValue());
        supply.setMatchedAt(LocalDateTime.now());
        supply = supplyRepository.save(supply);

        log.info("接单供给成功: supplyId={}, userId={}", id, userId);

        return convertToDTO(supply);
    }

    /**
     * 完成供给
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO completeSupply(Integer id, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 验证是否为供给所有者或接单者
        if (!supply.getUserId().equals(userId.intValue()) && 
            !userId.equals(supply.getMatchedUserId() != null ? supply.getMatchedUserId().longValue() : null)) {
            throw new RuntimeException("无权完成此供给");
        }

        supply.setStatus(PostStatus.completed);
        supply.setCompletedAt(LocalDateTime.now());
        supply = supplyRepository.save(supply);

        log.info("完成供给成功: supplyId={}, userId={}", id, userId);

        return convertToDTO(supply);
    }

    /**
     * 取消供给
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 供给DTO
     */
    @Transactional
    public SupplyDTO cancelSupply(Integer id, Long userId) {
        Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new RuntimeException("供给不存在"));

        // 验证是否为供给所有者
        if (!supply.getUserId().equals(userId.intValue())) {
            throw new RuntimeException("无权取消此供给");
        }

        supply.setStatus(PostStatus.cancelled);
        supply = supplyRepository.save(supply);

        log.info("取消供给成功: supplyId={}, userId={}", id, userId);

        return convertToDTO(supply);
    }

    /**
     * 将 Supply 实体转换为 SupplyDTO
     * @param supply 供给实体
     * @return 供给DTO
     */
    private SupplyDTO convertToDTO(Supply supply) {
        SupplyDTO dto = new SupplyDTO();
        dto.setId(supply.getId());
        dto.setTitle(supply.getTitle());
        dto.setContent(supply.getContent());
        dto.setCategory(supply.getCategory());
        dto.setTags(supply.getTags());
        dto.setAiKeywords(supply.getAiKeywords());
        dto.setUserId(supply.getUserId().longValue());
        dto.setStatus(supply.getStatus() != null ? supply.getStatus().name() : null);
        dto.setViewCount(supply.getViewCount());
        dto.setDeleted(supply.getDeleted());
        dto.setCreatedAt(supply.getCreatedAt());
        dto.setUpdatedAt(supply.getUpdatedAt());

        // 获取用户信息
        if (supply.getUserId() != null) {
            userRepository.findById(supply.getUserId().longValue()).ifPresent(user -> {
                dto.setUserNickname(user.getNickname());
                dto.setUserAvatar(user.getAvatar());
                dto.setUserStatus(user.getStatus() != null ? user.getStatus().name() : null);
                dto.setUserVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            });
        }

        return dto;
    }
}
