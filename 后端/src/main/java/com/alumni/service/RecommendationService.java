package com.alumni.service;

import com.alumni.dto.*;
import com.alumni.entity.Category;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.UserPreference;
import com.alumni.entity.enums.PostStatus;
import com.alumni.repository.CategoryRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.UserPreferenceRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private static final long SUPPLY_ID_OFFSET = 1000000L;
    private static final int MAX_RECOMMENDATIONS = 20;
    private static final double LONG_TERM_WEIGHT = 0.35;
    private static final double SHORT_TERM_WEIGHT = 0.35;
    private static final double EXPLORATION_RATIO = 0.30;

    private final PreferenceService preferenceService;
    private final UserPreferenceRepository userPreferenceRepository;
    private final NeedRepository needRepository;
    private final SupplyRepository supplyRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;

    /**
     * 推荐帖子DTO
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class RecommendedPost {
        private Long id;
        private String type;
        private String title;
        private String content;
        private String category;
        private Long categoryId;
        private List<String> tags;
        private Integer userId;
        private String status;
        private Integer viewCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Double score;
    }

    /**
     * 获取推荐列表
     */
    public List<RecommendedPost> getRecommendations(Long userId, String type, int limit) {
        UserPreferenceResponseDTO preference = preferenceService.getFullPreference(userId);

        List<RecommendedPost> allPosts = getPostsByType(type);

        int matchCount = (int) (limit * (1 - EXPLORATION_RATIO));
        int exploreCount = limit - matchCount;

        List<RecommendedPost> matchedPosts = getMatchedPosts(userId, allPosts, preference, matchCount);
        List<RecommendedPost> explorePosts = getExplorationPosts(userId, allPosts, preference, exploreCount);

        List<RecommendedPost> recommendations = new ArrayList<>();
        recommendations.addAll(matchedPosts);
        recommendations.addAll(explorePosts);
        Collections.shuffle(recommendations);

        if (recommendations.isEmpty()) {
            log.info("用户无偏好数据，返回热门内容: userId={}", userId);
            return getPopularPosts(type, limit);
        }

        log.info("生成推荐: userId={}, type={}, matched={}, explored={}",
                userId, type, matchedPosts.size(), explorePosts.size());
        return recommendations;
    }

    /**
     * 获取推荐详情（带分数）
     */
    public Map<String, Object> getRecommendationWithScores(Long userId, String type, int limit) {
        UserPreferenceResponseDTO preference = preferenceService.getFullPreference(userId);

        List<RecommendedPost> allPosts = getPostsByType(type);

        List<Map<String, Object>> recommendations = allPosts.stream()
                .filter(post -> !post.getUserId().equals(userId.intValue()))
                .map(post -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("post", post);
                    item.put("score", calculateTotalScore(post, preference));
                    item.put("longTermScore", calculateLongTermScore(post, preference.getLongTerm()));
                    item.put("shortTermScore", calculateShortTermScore(post, preference.getShortTerm()));
                    return item;
                })
                .sorted((m1, m2) -> Double.compare(
                        (Double) m2.get("score"), (Double) m1.get("score")))
                .limit(limit > 0 ? limit : MAX_RECOMMENDATIONS)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("recommendations", recommendations);
        result.put("preference", preference);
        return result;
    }

    /**
     * 获取推荐理由
     */
    public RecommendationReasonDTO getRecommendationReason(Long userId, Long postId) {
        UserPreferenceResponseDTO preference = preferenceService.getFullPreference(userId);
        RecommendedPost post = getPostById(postId);

        if (post == null) {
            return null;
        }

        List<RecommendationReasonDTO.ReasonItem> reasons = new ArrayList<>();

        // 行业匹配
        if (preference.getLongTerm() != null && preference.getLongTerm().getIndustries() != null) {
            boolean matched = false;
            if (post.getTags() != null) {
                for (String tag : post.getTags()) {
                    if (preference.getLongTerm().getIndustries().contains(tag.trim())) {
                        matched = true;
                        break;
                    }
                }
            }
            reasons.add(RecommendationReasonDTO.ReasonItem.builder()
                    .type("industry")
                    .match(matched)
                    .description(matched ? "匹配您的行业偏好" : "不在您的行业偏好中")
                    .build());
        }

        // 关键词匹配
        if (preference.getShortTerm() != null && preference.getShortTerm().getRecentKeywords() != null) {
            List<String> matchedKeywords = new ArrayList<>();
            if (post.getTags() != null) {
                for (String tag : post.getTags()) {
                    for (ShortTermPreferenceDTO.RecentKeyword kw : preference.getShortTerm().getRecentKeywords()) {
                        if (tag.trim().equalsIgnoreCase(kw.getKeyword())) {
                            matchedKeywords.add(kw.getKeyword());
                        }
                    }
                }
            }
            reasons.add(RecommendationReasonDTO.ReasonItem.builder()
                    .type("keyword")
                    .match(!matchedKeywords.isEmpty())
                    .description(matchedKeywords.isEmpty() ? "无关键词匹配" :
                            "包含您关注的关键词：" + String.join("、", matchedKeywords))
                    .build());
        }

        // 探索推荐
        Set<Long> explored = getExploredCategories(userId);
        boolean isExploration = post.getCategoryId() != null && !explored.contains(post.getCategoryId());
        reasons.add(RecommendationReasonDTO.ReasonItem.builder()
                .type("exploration")
                .match(isExploration)
                .description(isExploration ? "新领域探索推荐" : "您已探索过的领域")
                .build());

        Map<String, Double> scores = new HashMap<>();
        scores.put("total", calculateTotalScore(post, preference));
        scores.put("longTerm", calculateLongTermScore(post, preference.getLongTerm()));
        scores.put("shortTerm", calculateShortTermScore(post, preference.getShortTerm()));

        return RecommendationReasonDTO.builder()
                .postId(postId)
                .reasons(reasons)
                .scores(scores)
                .build();
    }

    // ========== 私有方法 ==========

    private List<RecommendedPost> getMatchedPosts(Long userId, List<RecommendedPost> allPosts,
            UserPreferenceResponseDTO preference, int limit) {

        return allPosts.stream()
                .filter(post -> !post.getUserId().equals(userId.intValue()))
                .map(post -> {
                    post.setScore(calculateTotalScore(post, preference));
                    return post;
                })
                .sorted((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<RecommendedPost> getExplorationPosts(Long userId, List<RecommendedPost> allPosts,
            UserPreferenceResponseDTO preference, int limit) {

        Set<Long> exploredCategories = getExploredCategories(userId);

        List<RecommendedPost> unexploredPosts = allPosts.stream()
                .filter(post -> !post.getUserId().equals(userId.intValue()))
                .filter(post -> post.getCategoryId() != null && !exploredCategories.contains(post.getCategoryId()))
                .collect(Collectors.toList());

        if (unexploredPosts.isEmpty()) {
            return allPosts.stream()
                    .filter(post -> !post.getUserId().equals(userId.intValue()))
                    .sorted((p1, p2) -> Integer.compare(
                            p2.getViewCount() != null ? p2.getViewCount() : 0,
                            p1.getViewCount() != null ? p1.getViewCount() : 0))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        Collections.shuffle(unexploredPosts);
        return unexploredPosts.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    private Set<Long> getExploredCategories(Long userId) {
        return userPreferenceRepository.findByUserId(userId)
                .map(pref -> {
                    try {
                        if (pref.getExploredCategories() == null || pref.getExploredCategories().isEmpty()) {
                            return new HashSet<Long>();
                        }
                        return objectMapper.readValue(pref.getExploredCategories(), new TypeReference<Set<Long>>() {});
                    } catch (Exception e) {
                        return new HashSet<Long>();
                    }
                })
                .orElse(new HashSet<>());
    }

    private double calculateTotalScore(RecommendedPost post, UserPreferenceResponseDTO preference) {
        double longTermScore = calculateLongTermScore(post, preference.getLongTerm());
        double shortTermScore = calculateShortTermScore(post, preference.getShortTerm());

        return longTermScore * LONG_TERM_WEIGHT + shortTermScore * SHORT_TERM_WEIGHT;
    }

    private double calculateLongTermScore(RecommendedPost post, LongTermPreferenceDTO longTerm) {
        if (longTerm == null) {
            return 0.0;
        }

        double score = 0.0;

        // 行业匹配
        if (longTerm.getIndustries() != null && post.getTags() != null) {
            for (String tag : post.getTags()) {
                if (longTerm.getIndustries().contains(tag.trim())) {
                    score += 0.4;
                    break;
                }
            }
        }

        // 合作类型匹配
        if (longTerm.getCooperationTypes() != null && post.getCategory() != null) {
            if (longTerm.getCooperationTypes().contains(post.getCategory())) {
                score += 0.3;
            }
        }

        // 地区匹配
        if (longTerm.getRegions() != null && post.getTags() != null) {
            for (String tag : post.getTags()) {
                if (longTerm.getRegions().contains(tag.trim())) {
                    score += 0.2;
                    break;
                }
            }
        }

        // 校友优先
        if (Boolean.TRUE.equals(longTerm.getPreferAlumni())) {
            score += 0.1;
        }

        return Math.min(score, 1.0);
    }

    private double calculateShortTermScore(RecommendedPost post, ShortTermPreferenceDTO shortTerm) {
        if (shortTerm == null) {
            return 0.0;
        }

        double score = 0.0;
        LocalDateTime now = LocalDateTime.now();

        // 最近关键词匹配
        if (shortTerm.getRecentKeywords() != null && post.getTags() != null) {
            for (String tag : post.getTags()) {
                String trimmedTag = tag.trim().toLowerCase();
                for (ShortTermPreferenceDTO.RecentKeyword kw : shortTerm.getRecentKeywords()) {
                    if (trimmedTag.equals(kw.getKeyword().toLowerCase())) {
                        double decay = calculateTimeDecay(kw.getUpdatedAt(), 7);
                        score += kw.getWeight() * decay;
                    }
                }
            }
        }

        // 临时兴趣匹配
        if (shortTerm.getTemporaryInterests() != null && post.getCategoryId() != null) {
            for (ShortTermPreferenceDTO.TemporaryInterest ti : shortTerm.getTemporaryInterests()) {
                if (post.getCategoryId().equals(ti.getCategoryId())) {
                    if (ti.getExpireAt() == null || now.isBefore(ti.getExpireAt())) {
                        score += ti.getWeight() * 0.5;
                    }
                }
            }
        }

        return Math.min(score, 1.0);
    }

    private double calculateTimeDecay(LocalDateTime updatedAt, int halfLifeDays) {
        if (updatedAt == null) {
            return 0.5;
        }
        long days = java.time.Duration.between(updatedAt, LocalDateTime.now()).toDays();
        return Math.pow(0.5, (double) days / halfLifeDays);
    }

    private List<RecommendedPost> getPopularPosts(String type, int limit) {
        List<RecommendedPost> posts = getPostsByType(type);

        return posts.stream()
                .sorted((p1, p2) -> Integer.compare(
                        p2.getViewCount() != null ? p2.getViewCount() : 0,
                        p1.getViewCount() != null ? p1.getViewCount() : 0))
                .limit(limit > 0 ? limit : MAX_RECOMMENDATIONS)
                .collect(Collectors.toList());
    }

    private List<RecommendedPost> getPostsByType(String type) {
        List<RecommendedPost> posts = new ArrayList<>();

        // 获取分类映射
        Map<String, Long> categoryMap = new HashMap<>();
        categoryRepository.findAll().forEach(c -> categoryMap.put(c.getName(), c.getId()));

        if ("demand".equalsIgnoreCase(type)) {
            List<Need> needs = needRepository.findByDeleted(0);
            for (Need n : needs) {
                if (n.getStatus() == PostStatus.published) {
                    posts.add(convertNeedToPost(n, categoryMap));
                }
            }
        } else {
            List<Supply> supplies = supplyRepository.findAll();
            for (Supply s : supplies) {
                if (s.getDeleted() == 0 && s.getStatus() == PostStatus.published) {
                    posts.add(convertSupplyToPost(s, categoryMap));
                }
            }
        }
        return posts;
    }

    private RecommendedPost getPostById(Long id) {
        Map<String, Long> categoryMap = new HashMap<>();
        categoryRepository.findAll().forEach(c -> categoryMap.put(c.getName(), c.getId()));

        if (id >= SUPPLY_ID_OFFSET) {
            Long originalId = id - SUPPLY_ID_OFFSET;
            return supplyRepository.findById(originalId.intValue())
                    .filter(s -> s.getDeleted() == 0)
                    .map(s -> convertSupplyToPost(s, categoryMap))
                    .orElse(null);
        } else {
            return needRepository.findById(id.intValue())
                    .filter(n -> n.getDeleted() == 0)
                    .map(n -> convertNeedToPost(n, categoryMap))
                    .orElse(null);
        }
    }

    private RecommendedPost convertNeedToPost(Need need, Map<String, Long> categoryMap) {
        RecommendedPost post = new RecommendedPost();
        post.setId(need.getId().longValue());
        post.setType("demand");
        post.setTitle(need.getTitle());
        post.setContent(need.getContent());
        post.setCategory(need.getCategory());
        post.setCategoryId(categoryMap.get(need.getCategory()));
        post.setTags(need.getTagList());
        post.setUserId(need.getUserId());
        post.setStatus(need.getStatus() != null ? need.getStatus().name() : null);
        post.setViewCount(need.getViewCount());
        post.setCreatedAt(need.getCreatedAt());
        post.setUpdatedAt(need.getUpdatedAt());
        return post;
    }

    private RecommendedPost convertSupplyToPost(Supply supply, Map<String, Long> categoryMap) {
        RecommendedPost post = new RecommendedPost();
        post.setId(supply.getId().longValue() + SUPPLY_ID_OFFSET);
        post.setType("supply");
        post.setTitle(supply.getTitle());
        post.setContent(supply.getContent());
        post.setCategory(supply.getCategory());
        post.setCategoryId(categoryMap.get(supply.getCategory()));
        post.setTags(supply.getTagList());
        post.setUserId(supply.getUserId());
        post.setStatus(supply.getStatus() != null ? supply.getStatus().name() : null);
        post.setViewCount(supply.getViewCount());
        post.setCreatedAt(supply.getCreatedAt());
        post.setUpdatedAt(supply.getUpdatedAt());
        return post;
    }
}
