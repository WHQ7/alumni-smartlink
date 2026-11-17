package com.alumni.service;

import com.alumni.dto.*;
import com.alumni.entity.Category;
import com.alumni.entity.UserBehavior;
import com.alumni.entity.UserPreference;
import com.alumni.repository.CategoryRepository;
import com.alumni.repository.UserBehaviorRepository;
import com.alumni.repository.UserPreferenceRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户偏好服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final UserBehaviorRepository userBehaviorRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;

    private static final int BEHAVIOR_ANALYSIS_LIMIT = 100;
    private static final double DECAY_FACTOR = 0.95;
    private static final int SHORT_TERM_HALF_LIFE_DAYS = 7;
    private static final int TEMPORARY_INTEREST_EXPIRE_DAYS = 14;

    /**
     * 获取或创建用户偏好
     */
    @Transactional
    public UserPreferenceDTO getOrCreatePreference(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserPreference newPref = UserPreference.builder()
                            .userId(userId)
                            .categoryWeights("{}")
                            .keywordWeights("{}")
                            .industryWeights("{}")
                            .longTermPreferences("{}")
                            .shortTermPreferences("{}")
                            .exploredCategories("[]")
                            .build();
                    return userPreferenceRepository.save(newPref);
                });
        return convertToDTO(preference);
    }

    /**
     * 获取完整用户偏好
     */
    @Transactional
    public UserPreferenceResponseDTO getFullPreference(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserPreference newPref = UserPreference.builder()
                            .userId(userId)
                            .categoryWeights("{}")
                            .keywordWeights("{}")
                            .industryWeights("{}")
                            .longTermPreferences("{}")
                            .shortTermPreferences("{}")
                            .exploredCategories("[]")
                            .build();
                    return userPreferenceRepository.save(newPref);
                });

        return convertToFullDTO(preference);
    }

    /**
     * 更新用户偏好
     */
    @Transactional
    public UserPreferenceDTO updatePreference(Long userId, PreferenceUpdateRequest request) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());

        try {
            if (request.getCategoryWeights() != null) {
                preference.setCategoryWeights(objectMapper.writeValueAsString(request.getCategoryWeights()));
            }
            if (request.getKeywordWeights() != null) {
                preference.setKeywordWeights(objectMapper.writeValueAsString(request.getKeywordWeights()));
            }
            if (request.getIndustryWeights() != null) {
                preference.setIndustryWeights(objectMapper.writeValueAsString(request.getIndustryWeights()));
            }
        } catch (Exception e) {
            log.error("序列化偏好数据失败", e);
        }

        preference = userPreferenceRepository.save(preference);
        return convertToDTO(preference);
    }

    /**
     * 更新长期偏好
     */
    @Transactional
    public UserPreferenceResponseDTO updateLongTermPreference(Long userId, LongTermPreferenceDTO dto) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());

        try {
            preference.setLongTermPreferences(objectMapper.writeValueAsString(dto));
        } catch (Exception e) {
            log.error("序列化长期偏好数据失败", e);
        }

        preference = userPreferenceRepository.save(preference);
        return convertToFullDTO(preference);
    }

    /**
     * 重新计算用户偏好
     */
    @Transactional
    public void recalculatePreference(Long userId) {
        List<UserBehavior> behaviors = userBehaviorRepository.findRecentBehaviors(userId, BEHAVIOR_ANALYSIS_LIMIT);

        if (behaviors.isEmpty()) {
            log.info("用户无行为记录，跳过偏好计算: userId={}", userId);
            return;
        }

        Map<Long, Double> categoryWeights = calculateCategoryWeights(behaviors);
        Map<String, Double> keywordWeights = calculateKeywordWeights(behaviors);
        Map<String, Double> industryWeights = calculateIndustryWeights(behaviors);

        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());

        try {
            preference.setCategoryWeights(objectMapper.writeValueAsString(categoryWeights));
            preference.setKeywordWeights(objectMapper.writeValueAsString(keywordWeights));
            preference.setIndustryWeights(objectMapper.writeValueAsString(industryWeights));

            ShortTermPreferenceDTO shortTerm = buildShortTermPreference(behaviors, keywordWeights, categoryWeights);
            preference.setShortTermPreferences(objectMapper.writeValueAsString(shortTerm));

            Set<Long> exploredCategories = getExploredCategories(preference);
            exploredCategories.addAll(categoryWeights.keySet());
            preference.setExploredCategories(objectMapper.writeValueAsString(exploredCategories));

        } catch (Exception e) {
            log.error("序列化偏好数据失败", e);
        }

        userPreferenceRepository.save(preference);
        log.info("重新计算用户偏好: userId={}, categories={}, keywords={}",
                userId, categoryWeights.size(), keywordWeights.size());
    }

    /**
     * 应用短期兴趣衰减
     */
    @Transactional
    public void applyShortTermDecay(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (preference == null) {
            return;
        }

        try {
            ShortTermPreferenceDTO shortTerm = parseShortTermPreference(preference.getShortTermPreferences());
            if (shortTerm == null) {
                return;
            }

            LocalDateTime now = LocalDateTime.now();

            if (shortTerm.getRecentKeywords() != null) {
                shortTerm.getRecentKeywords().removeIf(kw -> {
                    double newWeight = applyDecay(kw.getWeight(), kw.getUpdatedAt(), SHORT_TERM_HALF_LIFE_DAYS);
                    kw.setWeight(newWeight);
                    return newWeight < 0.1;
                });
            }

            if (shortTerm.getTemporaryInterests() != null) {
                shortTerm.getTemporaryInterests()
                        .removeIf(ti -> ti.getExpireAt() != null && now.isAfter(ti.getExpireAt()));
            }

            if (shortTerm.getCurrentNeeds() != null) {
                shortTerm.getCurrentNeeds().removeIf(cn -> cn.getExpireAt() != null && now.isAfter(cn.getExpireAt()));
            }

            preference.setShortTermPreferences(objectMapper.writeValueAsString(shortTerm));
            userPreferenceRepository.save(preference);

        } catch (Exception e) {
            log.error("应用短期兴趣衰减失败: userId={}", userId, e);
        }
    }

    /**
     * 获取长期偏好
     */
    public LongTermPreferenceDTO getLongTermPreference(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (preference == null) {
            return createDefaultLongTermPreference();
        }
        return parseLongTermPreference(preference.getLongTermPreferences());
    }

    /**
     * 获取短期偏好
     */
    public ShortTermPreferenceDTO getShortTermPreference(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (preference == null) {
            return createDefaultShortTermPreference();
        }
        return parseShortTermPreference(preference.getShortTermPreferences());
    }

    /**
     * 获取已探索分类
     */
    public Set<Long> getExploredCategories(UserPreference preference) {
        if (preference.getExploredCategories() == null || preference.getExploredCategories().isEmpty()) {
            return new HashSet<>();
        }
        try {
            return objectMapper.readValue(preference.getExploredCategories(), new TypeReference<Set<Long>>() {});
        } catch (Exception e) {
            return new HashSet<>();
        }
    }

    /**
     * 获取探索建议
     */
    public ExplorationDTO getExplorationSuggestions(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (preference == null) {
            return createDefaultExploration();
        }

        Set<Long> explored = getExploredCategories(preference);
        List<ExplorationDTO.ExplorationSuggestion> suggestions = new ArrayList<>();

        List<Category> allCategories = categoryRepository.findAll();

        for (Category cat : allCategories) {
            if (!explored.contains(cat.getId())) {
                suggestions.add(new ExplorationDTO.ExplorationSuggestion(
                        cat.getId(),
                        cat.getName(),
                        "您尚未探索的领域",
                        "unexplored"));
            }
        }

        if (suggestions.size() > 5) {
            Collections.shuffle(suggestions);
            suggestions = suggestions.subList(0, 5);
        }

        return new ExplorationDTO(suggestions, preference.getLastExplorationAt());
    }

    /**
     * 记录探索反馈
     */
    @Transactional
    public void recordExplorationFeedback(Long userId, Long categoryId, boolean interested) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());

        try {
            Set<Long> explored = getExploredCategories(preference);
            explored.add(categoryId);
            preference.setExploredCategories(objectMapper.writeValueAsString(explored));

            if (interested) {
                ShortTermPreferenceDTO shortTerm = parseShortTermPreference(preference.getShortTermPreferences());
                if (shortTerm == null) {
                    shortTerm = createDefaultShortTermPreference();
                }

                if (shortTerm.getTemporaryInterests() == null) {
                    shortTerm.setTemporaryInterests(new ArrayList<>());
                }

                String categoryName = categoryRepository.findById(categoryId)
                        .map(Category::getName).orElse("未知类别");

                ShortTermPreferenceDTO.TemporaryInterest ti = new ShortTermPreferenceDTO.TemporaryInterest(
                        categoryId,
                        categoryName,
                        0.5,
                        LocalDateTime.now().plusDays(TEMPORARY_INTEREST_EXPIRE_DAYS));
                shortTerm.getTemporaryInterests().add(ti);
                preference.setShortTermPreferences(objectMapper.writeValueAsString(shortTerm));
            }

            preference.setLastExplorationAt(LocalDateTime.now());
            userPreferenceRepository.save(preference);

        } catch (Exception e) {
            log.error("记录探索反馈失败: userId={}, categoryId={}", userId, categoryId, e);
        }
    }

    /**
     * 执行AI诊断
     */
    @Transactional
    public AIDiagnosisDTO performAIDiagnosis(Long userId) {
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (preference == null) {
            return createDefaultAIDiagnosis();
        }

        List<UserBehavior> behaviors = userBehaviorRepository.findRecentBehaviors(userId, BEHAVIOR_ANALYSIS_LIMIT);

        List<String> coreInterests = extractCoreInterests(behaviors);
        List<String> suggestions = generateSuggestions(preference, behaviors);
        List<String> recommendedTags = extractRecommendedTags(behaviors);
        List<String> explorationSuggestions = generateExplorationSuggestions(userId);

        AIDiagnosisDTO diagnosis = new AIDiagnosisDTO(
                coreInterests,
                suggestions,
                recommendedTags,
                explorationSuggestions,
                LocalDateTime.now()
        );

        try {
            preference.setAiDiagnosisResult(objectMapper.writeValueAsString(diagnosis));
            userPreferenceRepository.save(preference);
        } catch (Exception e) {
            log.error("保存AI诊断结果失败", e);
        }

        return diagnosis;
    }

    // ========== 私有方法 ==========

    private Map<Long, Double> calculateCategoryWeights(List<UserBehavior> behaviors) {
        Map<Long, Double> weights = new HashMap<>();

        for (UserBehavior behavior : behaviors) {
            if (behavior.getCategoryId() != null) {
                Long categoryId = behavior.getCategoryId();
                double currentWeight = weights.getOrDefault(categoryId, 0.0);
                double timeDecay = calculateTimeDecay(behavior.getCreatedAt());
                weights.put(categoryId, currentWeight + behavior.getWeight() * timeDecay);
            }
        }

        double maxWeight = weights.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        weights.replaceAll((k, v) -> v / maxWeight);

        return weights;
    }

    private Map<String, Double> calculateKeywordWeights(List<UserBehavior> behaviors) {
        Map<String, Double> weights = new HashMap<>();

        for (UserBehavior behavior : behaviors) {
            if (behavior.getTags() != null && !behavior.getTags().isEmpty()) {
                String[] tags = behavior.getTags().split(",");
                double timeDecay = calculateTimeDecay(behavior.getCreatedAt());
                double perTagWeight = behavior.getWeight() * timeDecay / tags.length;

                for (String tag : tags) {
                    String trimmedTag = tag.trim().toLowerCase();
                    if (!trimmedTag.isEmpty()) {
                        double currentWeight = weights.getOrDefault(trimmedTag, 0.0);
                        weights.put(trimmedTag, currentWeight + perTagWeight);
                    }
                }
            }
        }

        double maxWeight = weights.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        weights.replaceAll((k, v) -> v / maxWeight);

        return weights.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(50)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
    }

    private Map<String, Double> calculateIndustryWeights(List<UserBehavior> behaviors) {
        Map<String, Double> weights = new HashMap<>();

        for (UserBehavior behavior : behaviors) {
            if (behavior.getTags() != null && !behavior.getTags().isEmpty()) {
                String[] tags = behavior.getTags().split(",");
                if (tags.length > 0) {
                    String industry = tags[0].trim();
                    if (!industry.isEmpty()) {
                        double timeDecay = calculateTimeDecay(behavior.getCreatedAt());
                        double currentWeight = weights.getOrDefault(industry, 0.0);
                        weights.put(industry, currentWeight + behavior.getWeight() * timeDecay);
                    }
                }
            }
        }

        double maxWeight = weights.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        weights.replaceAll((k, v) -> v / maxWeight);

        return weights;
    }

    private ShortTermPreferenceDTO buildShortTermPreference(List<UserBehavior> behaviors,
            Map<String, Double> keywordWeights, Map<Long, Double> categoryWeights) {

        LocalDateTime now = LocalDateTime.now();
        List<ShortTermPreferenceDTO.RecentKeyword> recentKeywords = new ArrayList<>();

        for (Map.Entry<String, Double> entry : keywordWeights.entrySet()) {
            recentKeywords.add(new ShortTermPreferenceDTO.RecentKeyword(
                    entry.getKey(),
                    entry.getValue(),
                    now));
        }

        if (recentKeywords.size() > 20) {
            recentKeywords = recentKeywords.subList(0, 20);
        }

        return new ShortTermPreferenceDTO(recentKeywords, new ArrayList<>(), new ArrayList<>());
    }

    private double calculateTimeDecay(LocalDateTime behaviorTime) {
        if (behaviorTime == null) {
            return 1.0;
        }

        long days = java.time.Duration.between(behaviorTime, LocalDateTime.now()).toDays();
        return Math.pow(DECAY_FACTOR, days);
    }

    private double applyDecay(double currentWeight, LocalDateTime updatedAt, int halfLifeDays) {
        if (updatedAt == null) {
            return currentWeight * 0.5;
        }
        long days = java.time.Duration.between(updatedAt, LocalDateTime.now()).toDays();
        double decayFactor = Math.pow(0.5, (double) days / halfLifeDays);
        return currentWeight * decayFactor;
    }

    private UserPreferenceDTO convertToDTO(UserPreference preference) {
        try {
            Map<Long, Double> categoryWeights = preference.getCategoryWeights() != null
                    ? objectMapper.readValue(preference.getCategoryWeights(), new TypeReference<Map<Long, Double>>() {})
                    : new HashMap<>();
            Map<String, Double> keywordWeights = preference.getKeywordWeights() != null
                    ? objectMapper.readValue(preference.getKeywordWeights(), new TypeReference<Map<String, Double>>() {})
                    : new HashMap<>();
            Map<String, Double> industryWeights = preference.getIndustryWeights() != null
                    ? objectMapper.readValue(preference.getIndustryWeights(), new TypeReference<Map<String, Double>>() {})
                    : new HashMap<>();

            return new UserPreferenceDTO(
                    preference.getId(),
                    preference.getUserId(),
                    categoryWeights,
                    keywordWeights,
                    industryWeights,
                    preference.getUpdatedAt());
        } catch (Exception e) {
            log.error("解析偏好数据失败", e);
            return new UserPreferenceDTO(preference.getId(), preference.getUserId(),
                    new HashMap<>(), new HashMap<>(), new HashMap<>(), preference.getUpdatedAt());
        }
    }

    private UserPreferenceResponseDTO convertToFullDTO(UserPreference preference) {
        return UserPreferenceResponseDTO.builder()
                .userId(preference.getUserId())
                .longTerm(parseLongTermPreference(preference.getLongTermPreferences()))
                .shortTerm(parseShortTermPreference(preference.getShortTermPreferences()))
                .exploration(getExplorationSuggestions(preference.getUserId()))
                .aiDiagnosis(parseAIDiagnosis(preference.getAiDiagnosisResult()))
                .lastUpdated(preference.getUpdatedAt())
                .build();
    }

    private LongTermPreferenceDTO parseLongTermPreference(String json) {
        if (json == null || json.isEmpty() || json.equals("{}")) {
            return createDefaultLongTermPreference();
        }
        try {
            return objectMapper.readValue(json, LongTermPreferenceDTO.class);
        } catch (Exception e) {
            log.error("解析长期偏好失败", e);
            return createDefaultLongTermPreference();
        }
    }

    private ShortTermPreferenceDTO parseShortTermPreference(String json) {
        if (json == null || json.isEmpty() || json.equals("{}")) {
            return createDefaultShortTermPreference();
        }
        try {
            return objectMapper.readValue(json, ShortTermPreferenceDTO.class);
        } catch (Exception e) {
            log.error("解析短期偏好失败", e);
            return createDefaultShortTermPreference();
        }
    }

    private AIDiagnosisDTO parseAIDiagnosis(String json) {
        if (json == null || json.isEmpty() || json.equals("{}")) {
            return null;
        }
        try {
            return objectMapper.readValue(json, AIDiagnosisDTO.class);
        } catch (Exception e) {
            log.error("解析AI诊断结果失败", e);
            return null;
        }
    }

    private LongTermPreferenceDTO createDefaultLongTermPreference() {
        LongTermPreferenceDTO dto = new LongTermPreferenceDTO();
        dto.setIndustries(new ArrayList<>());
        dto.setCooperationTypes(new ArrayList<>());
        dto.setRegions(new ArrayList<>());
        dto.setPreferAlumni(true);
        dto.setIdentityTags(new ArrayList<>());
        return dto;
    }

    private ShortTermPreferenceDTO createDefaultShortTermPreference() {
        ShortTermPreferenceDTO dto = new ShortTermPreferenceDTO();
        dto.setRecentKeywords(new ArrayList<>());
        dto.setCurrentNeeds(new ArrayList<>());
        dto.setTemporaryInterests(new ArrayList<>());
        return dto;
    }

    private ExplorationDTO createDefaultExploration() {
        return new ExplorationDTO(new ArrayList<>(), null);
    }

    private AIDiagnosisDTO createDefaultAIDiagnosis() {
        return new AIDiagnosisDTO(
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                LocalDateTime.now()
        );
    }

    private List<String> extractCoreInterests(List<UserBehavior> behaviors) {
        Map<String, Integer> tagCount = new HashMap<>();
        for (UserBehavior behavior : behaviors) {
            if (behavior.getTags() != null) {
                String[] tags = behavior.getTags().split(",");
                for (String tag : tags) {
                    String trimmed = tag.trim();
                    if (!trimmed.isEmpty()) {
                        tagCount.merge(trimmed, 1, Integer::sum);
                    }
                }
            }
        }
        return tagCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> generateSuggestions(UserPreference preference, List<UserBehavior> behaviors) {
        List<String> suggestions = new ArrayList<>();
        if (behaviors.size() < 10) {
            suggestions.add("建议多浏览一些帖子，以便更好地了解您的兴趣");
        }
        if (preference.getLongTermPreferences() == null || preference.getLongTermPreferences().equals("{}")) {
            suggestions.add("建议设置您的长期偏好，以获得更精准的推荐");
        }
        return suggestions;
    }

    private List<String> extractRecommendedTags(List<UserBehavior> behaviors) {
        Map<String, Double> tagWeights = new HashMap<>();
        for (UserBehavior behavior : behaviors) {
            if (behavior.getTags() != null) {
                String[] tags = behavior.getTags().split(",");
                double timeDecay = calculateTimeDecay(behavior.getCreatedAt());
                for (String tag : tags) {
                    String trimmed = tag.trim();
                    if (!trimmed.isEmpty()) {
                        tagWeights.merge(trimmed, behavior.getWeight() * timeDecay, Double::sum);
                    }
                }
            }
        }
        return tagWeights.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> generateExplorationSuggestions(Long userId) {
        ExplorationDTO exploration = getExplorationSuggestions(userId);
        return exploration.getSuggestions().stream()
                .map(ExplorationDTO.ExplorationSuggestion::getCategoryName)
                .limit(3)
                .collect(Collectors.toList());
    }
}
