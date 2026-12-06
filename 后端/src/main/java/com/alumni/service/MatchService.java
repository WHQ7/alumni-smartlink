package com.alumni.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.alumni.dto.KeywordExtractionResultDTO;
import com.alumni.dto.MatchDTO;
import com.alumni.dto.MatchResultDTO;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.User;
import com.alumni.entity.enums.PostStatus;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.UserRepository;
import com.alumni.service.DeepSeekService;
import com.alumni.util.ScoreCalculator;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 智能匹配服务
 * 使用四维加权评分匹配；Topsis 类型和方法名为兼容早期接口而保留。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchService {

    private final NeedRepository needRepository;
    private final SupplyRepository supplyRepository;
    private final UserRepository userRepository;
    private final ScoreCalculator scoreCalculator;
    private final DeepSeekService deepSeekService;

    // 匹配缓存（24小时有效期）
    private final ConcurrentHashMap<String, CacheEntry> matchCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_HOURS = 24;

    // 当前加权评分维度（历史 TOPSIS 命名保留以兼容客户端）
    private static final List<TopsisDimension> DIMENSIONS = Arrays.asList(
            new TopsisDimension("类别匹配", 0.20, true),
            new TopsisDimension("标签匹配", 0.40, true),
            new TopsisDimension("AI关键词匹配", 0.30, true),
            new TopsisDimension("背景匹配", 0.10, true));

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopsisDimension {
        private String name;
        private double weight;
        private boolean benefit;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopsisResult {
        private Integer postId;
        private String postType;
        private double closeness;
        private double distanceToIdeal;
        private double distanceToNegativeIdeal;
        private int rank;
        private double[] dimensionScores;
        private double[] rawScores;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class CacheEntry {
        private List<MatchResultDTO> results;
        private LocalDateTime expireAt;
        
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expireAt);
        }
    }

    /**
     * 获取推荐匹配
     * 用户发布需求时，匹配供给；用户发布供给时，匹配需求
     * 
     * @param userId 当前用户ID
     * @param limit 返回数量限制
     * @param forceRefresh 是否强制刷新缓存
     * @param type 匹配类型（demand/supply），为空则同时匹配两种
     * @return 匹配结果列表
     */
    public List<MatchResultDTO> getRecommendations(Long userId, int limit, boolean forceRefresh, String type) {
        if (forceRefresh) {
            clearUserCache(userId);
        }
        return getRecommendations(userId, limit, type);
    }

    /**
     * 获取推荐匹配（内部方法）
     * 用户发布需求时，匹配供给；用户发布供给时，匹配需求
     * 
     * @param userId 当前用户ID
     * @param limit 返回数量限制
     * @param type 匹配类型（demand/supply），为空则同时匹配两种
     * @return 匹配结果列表
     */
    private List<MatchResultDTO> getRecommendations(Long userId, int limit, String type) {
        // 获取用户发布的需求和供给
        List<Need> userNeeds = needRepository.findByUserId(userId.intValue());
        List<Supply> userSupplies = supplyRepository.findByUserId(userId.intValue());

        if (userNeeds.isEmpty() && userSupplies.isEmpty()) {
            return Collections.emptyList();
        }

        List<MatchResultDTO> allMatches = new ArrayList<>();

        // 如果 type 为空或为 demand，对于每个需求，匹配供给
        if (type == null || "demand".equalsIgnoreCase(type)) {
            for (Need need : userNeeds) {
                if (need.getStatus() == PostStatus.published && need.getDeleted() == 0) {
                    List<MatchResultDTO> matches = matchNeedWithSupplies(need, userId, limit);
                    allMatches.addAll(matches);
                }
            }
        }

        // 如果 type 为空或为 supply，对于每个供给，匹配需求
        if (type == null || "supply".equalsIgnoreCase(type)) {
            for (Supply supply : userSupplies) {
                if (supply.getStatus() == PostStatus.published && supply.getDeleted() == 0) {
                    List<MatchResultDTO> matches = matchSupplyWithNeeds(supply, userId, limit);
                    allMatches.addAll(matches);
                }
            }
        }

        // 按匹配分数排序，去重
        Map<Integer, MatchResultDTO> uniqueMatches = new HashMap<>();
        for (MatchResultDTO match : allMatches) {
            String key = match.getPostType() + "_" + match.getPostId();
            if (!uniqueMatches.containsKey(key) || 
                uniqueMatches.get(key).getMatchScore() < match.getMatchScore()) {
                uniqueMatches.put(match.getPostId(), match);
            }
        }

        return uniqueMatches.values().stream()
                .sorted((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 分析特定匹配
     * 分析用户帖子与特定帖子的匹配度
     * 
     * @param userId 当前用户ID
     * @param targetPostId 目标帖子ID
     * @param targetPostType 目标帖子类型（need/supply）
     * @return 匹配详情
     */
    public MatchResultDTO analyzeMatch(Long userId, Integer targetPostId, String targetPostType) {
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if ("supply".equalsIgnoreCase(targetPostType)) {
            Supply targetSupply = supplyRepository.findById(targetPostId)
                    .orElseThrow(() -> new RuntimeException("供给不存在"));

            // 找到用户最近的需求来匹配
            List<Need> userNeeds = needRepository.findByUserIdAndDeleted(userId.intValue(), 0, PageRequest.of(0, 1))
                    .getContent();
            if (userNeeds.isEmpty()) {
                throw new RuntimeException("您还没有发布需求，无法进行匹配分析");
            }

            Need userNeed = userNeeds.get(0);
            return calculateMatchScore(userNeed, targetSupply, currentUser);
        } else if ("need".equalsIgnoreCase(targetPostType)) {
            Need targetNeed = needRepository.findByIdAndDeleted(targetPostId, 0)
                    .orElseThrow(() -> new RuntimeException("需求不存在"));

            // 找到用户最近的供给来匹配
            List<Supply> userSupplies = supplyRepository.findByUserIdAndDeleted(userId.intValue(), 0, PageRequest.of(0, 1))
                    .getContent();
            if (userSupplies.isEmpty()) {
                throw new RuntimeException("您还没有发布供给，无法进行匹配分析");
            }

            Supply userSupply = userSupplies.get(0);
            return calculateMatchScore(targetNeed, userSupply, currentUser);
        }

        throw new RuntimeException("无效的帖子类型");
    }

    /**
     * 从用户输入文本中提取关键词
     * 使用 DeepSeek AI 进行关键词提取
     * 
     * @param text 用户输入的描述文本
     * @return 关键词提取结果
     */
    public KeywordExtractionResultDTO extractKeywordsFromText(String text) {
        log.info("开始AI关键词提取，输入文本: {}", text);
        
        List<String> keywords;
        String message = "关键词提取成功";
        
        try {
            keywords = deepSeekService.extractKeywordsList(text, null);
            log.info("AI提取的关键词: {}", keywords);
            
            if (keywords == null || keywords.isEmpty()) {
                keywords = Arrays.stream(text.split("[,，\\s]+"))
                        .filter(s -> s.length() >= 2)
                        .limit(10)
                        .collect(Collectors.toList());
                message = "AI提取失败，已使用基础分词";
            }
        } catch (Exception e) {
            log.warn("AI关键词提取失败: {}", e.getMessage());
            keywords = Arrays.stream(text.split("[,，\\s]+"))
                    .filter(s -> s.length() >= 2)
                    .limit(10)
                    .collect(Collectors.toList());
            message = "AI服务暂时不可用，已使用基础分词";
        }
        
        KeywordExtractionResultDTO result = new KeywordExtractionResultDTO();
        result.setKeywords(keywords);
        result.setSourceText(text);
        result.setMessage(message);
        
        log.info("关键词提取完成，共 {} 个关键词", keywords.size());
        return result;
    }

    /**
     * 自动匹配（基于关键词）
     * 
     * @param keyword 关键词
     * @param postType 帖子类型（need/supply）
     * @param limit 返回数量限制
     * @return 匹配结果列表
     */
    public List<MatchDTO> autoMatch(String keyword, String postType, int limit) {
        List<MatchDTO> results = new ArrayList<>();

        if ("need".equalsIgnoreCase(postType) || postType == null) {
            List<Need> needs = needRepository.searchByKeyword(keyword);
            for (Need need : needs) {
                if (need.getDeleted() == 0 && need.getStatus() == PostStatus.published) {
                    results.add(convertNeedToMatchDTO(need));
                }
            }
        }

        if ("supply".equalsIgnoreCase(postType) || postType == null) {
            List<Supply> supplies = supplyRepository.searchByKeyword(keyword);
            for (Supply supply : supplies) {
                if (supply.getDeleted() == 0 && supply.getStatus() == PostStatus.published) {
                    results.add(convertSupplyToMatchDTO(supply));
                }
            }
        }

        return results.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * AI智能关键词匹配
     * 使用AI提取关键词后进行智能匹配，并计算匹配分数
     * 
     * @param userInput 用户输入的描述
     * @param postType 帖子类型（need/supply）
     * @param limit 返回数量限制
     * @return 匹配结果列表
     */
    public List<MatchDTO> autoMatchWithAI(String userInput, String postType, int limit) {
        log.info("AI关键词匹配开始，用户输入: {}", userInput);
        
        List<String> aiKeywords;
        try {
            aiKeywords = deepSeekService.extractKeywordsList(userInput, null);
            log.info("AI提取的关键词: {}", aiKeywords);
        } catch (Exception e) {
            log.warn("AI关键词提取失败，使用原始输入: {}", e.getMessage());
            aiKeywords = Arrays.stream(userInput.split("[,，\\s]+"))
                    .filter(s -> s.length() >= 2)
                    .collect(Collectors.toList());
        }
        
        if (aiKeywords.isEmpty()) {
            aiKeywords = Arrays.asList(userInput);
        }
        
        List<MatchDTO> results = new ArrayList<>();
        Map<Integer, MatchDTO> uniqueResults = new HashMap<>();
        
        for (String keyword : aiKeywords) {
            if (keyword == null || keyword.trim().isEmpty()) continue;
            
            if ("need".equalsIgnoreCase(postType) || postType == null) {
                List<Need> needs = needRepository.searchByKeyword(keyword.trim());
                for (Need need : needs) {
                    if (need.getDeleted() == 0 && need.getStatus() == PostStatus.published) {
                        if (!uniqueResults.containsKey(need.getId())) {
                            MatchDTO dto = convertNeedToMatchDTOWithScore(need, aiKeywords, userInput);
                            uniqueResults.put(need.getId(), dto);
                        }
                    }
                }
            }

            if ("supply".equalsIgnoreCase(postType) || postType == null) {
                List<Supply> supplies = supplyRepository.searchByKeyword(keyword.trim());
                for (Supply supply : supplies) {
                    if (supply.getDeleted() == 0 && supply.getStatus() == PostStatus.published) {
                        if (!uniqueResults.containsKey(supply.getId())) {
                            MatchDTO dto = convertSupplyToMatchDTOWithScore(supply, aiKeywords, userInput);
                            uniqueResults.put(supply.getId(), dto);
                        }
                    }
                }
            }
        }
        
        results = uniqueResults.values().stream()
                .sorted((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()))
                .limit(limit)
                .collect(Collectors.toList());
        
        log.info("AI关键词匹配完成，找到 {} 条结果", results.size());
        return results;
    }
    
    /**
     * 转换 Need 到 MatchDTO（带匹配分数）
     */
    private MatchDTO convertNeedToMatchDTOWithScore(Need need, List<String> aiKeywords, String userInput) {
        MatchDTO dto = new MatchDTO();
        dto.setPostId(need.getId());
        dto.setPostType("need");
        dto.setTitle(need.getTitle());
        
        String content = need.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentSummary(content.substring(0, 100) + "...");
        } else {
            dto.setContentSummary(content);
        }
        
        int matchScore = calculateKeywordMatchScore(need.getTitle(), need.getContent(), need.getTags(), aiKeywords, userInput);
        dto.setMatchScore(matchScore);
        dto.setPrimaryMatchReason(generatePrimaryMatchReason(aiKeywords, need.getTagList()));
        dto.setCategory(need.getCategory());
        dto.setTags(need.getTagList());
        dto.setCreatedAt(need.getCreatedAt());

        userRepository.findById(need.getUserId().longValue()).ifPresent(user -> {
            dto.setPublisherNickname(user.getNickname());
            dto.setPublisherAvatar(user.getAvatar());
            dto.setPublisherVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
        });

        return dto;
    }
    
    /**
     * 转换 Supply 到 MatchDTO（带匹配分数）
     */
    private MatchDTO convertSupplyToMatchDTOWithScore(Supply supply, List<String> aiKeywords, String userInput) {
        MatchDTO dto = new MatchDTO();
        dto.setPostId(supply.getId());
        dto.setPostType("supply");
        dto.setTitle(supply.getTitle());
        
        String content = supply.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentSummary(content.substring(0, 100) + "...");
        } else {
            dto.setContentSummary(content);
        }
        
        int matchScore = calculateKeywordMatchScore(supply.getTitle(), supply.getContent(), supply.getTags(), aiKeywords, userInput);
        dto.setMatchScore(matchScore);
        dto.setPrimaryMatchReason(generatePrimaryMatchReason(aiKeywords, supply.getTagList()));
        dto.setCategory(supply.getCategory());
        dto.setTags(supply.getTagList());
        dto.setCreatedAt(supply.getCreatedAt());

        userRepository.findById(supply.getUserId().longValue()).ifPresent(user -> {
            dto.setPublisherNickname(user.getNickname());
            dto.setPublisherAvatar(user.getAvatar());
            dto.setPublisherVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
        });

        return dto;
    }
    
    /**
     * 计算关键词匹配分数
     */
    private int calculateKeywordMatchScore(String title, String content, String tags, List<String> aiKeywords, String userInput) {
        int score = 20;
        
        String fullText = (title != null ? title : "") + " " + (content != null ? content : "");
        String lowerText = fullText.toLowerCase();
        
        int matchCount = 0;
        for (String keyword : aiKeywords) {
            if (keyword != null && lowerText.contains(keyword.toLowerCase())) {
                matchCount++;
                if (title != null && title.toLowerCase().contains(keyword.toLowerCase())) {
                    score += 15;
                } else {
                    score += 10;
                }
            }
        }
        
        if (tags != null && !tags.isEmpty()) {
            List<String> tagList = Arrays.asList(tags.split(","));
            for (String keyword : aiKeywords) {
                if (keyword != null) {
                    for (String tag : tagList) {
                        if (tag.trim().equalsIgnoreCase(keyword.trim())) {
                            score += 12;
                            break;
                        }
                    }
                }
            }
        }
        
        if (matchCount > 0) {
            double coverage = (double) matchCount / aiKeywords.size();
            score += (int) (coverage * 20);
        }
        
        return Math.min(score, 100);
    }
    
    /**
     * 生成主要匹配原因
     */
    private String generatePrimaryMatchReason(List<String> aiKeywords, List<String> postTags) {
        if (postTags == null || postTags.isEmpty()) {
            return "关键词匹配";
        }
        
        List<String> matchedKeywords = new ArrayList<>();
        for (String keyword : aiKeywords) {
            if (keyword != null) {
                for (String tag : postTags) {
                    if (tag.trim().equalsIgnoreCase(keyword.trim())) {
                        matchedKeywords.add(keyword);
                        break;
                    }
                }
            }
        }
        
        if (!matchedKeywords.isEmpty()) {
            return "匹配关键词：" + String.join("、", matchedKeywords.subList(0, Math.min(3, matchedKeywords.size())));
        }
        
        return "内容相关匹配";
    }

    /**
     * 需求匹配供给
     */
    private List<MatchResultDTO> matchNeedWithSupplies(Need need, Long userId, int limit) {
        // 检查缓存
        String cacheKey = "need_" + need.getId();
        CacheEntry cached = matchCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.getResults().stream().limit(limit).collect(Collectors.toList());
        }

        // 获取所有活跃的供给
        List<Supply> supplies = supplyRepository.findActiveSupplies(PostStatus.published, PageRequest.of(0, 100));

        // 过滤掉自己的供给
        supplies = supplies.stream()
                .filter(s -> !s.getUserId().equals(userId.intValue()))
                .collect(Collectors.toList());

        if (supplies.isEmpty()) {
            return Collections.emptyList();
        }

        User currentUser = userRepository.findById(userId).orElse(null);
        if (currentUser == null) {
            return Collections.emptyList();
        }

        // 预提取标签
        scoreCalculator.preExtractTagsForSupplies(supplies);

        // 计算 TOPSIS
        List<TopsisResult> topsisResults = calculateTopsisForNeed(need, supplies, currentUser);

        // 转换为 MatchResultDTO
        List<MatchResultDTO> results = new ArrayList<>();
        for (TopsisResult tr : topsisResults) {
            Supply supply = supplies.stream().filter(s -> s.getId().equals(tr.getPostId())).findFirst().orElse(null);
            if (supply != null) {
                MatchResultDTO dto = buildMatchResultDTO(need, supply, currentUser, tr);
                results.add(dto);
            }
        }

        // 缓存结果
        matchCache.put(cacheKey, new CacheEntry(results, LocalDateTime.now().plusHours(CACHE_TTL_HOURS)));

        return results.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 供给匹配需求
     */
    private List<MatchResultDTO> matchSupplyWithNeeds(Supply supply, Long userId, int limit) {
        // 检查缓存
        String cacheKey = "supply_" + supply.getId();
        CacheEntry cached = matchCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.getResults().stream().limit(limit).collect(Collectors.toList());
        }

        // 获取所有活跃的需求
        List<Need> needs = needRepository.findActiveNeeds(PostStatus.published, PageRequest.of(0, 100));

        // 过滤掉自己的需求
        needs = needs.stream()
                .filter(n -> !n.getUserId().equals(userId.intValue()))
                .collect(Collectors.toList());

        if (needs.isEmpty()) {
            return Collections.emptyList();
        }

        User currentUser = userRepository.findById(userId).orElse(null);
        if (currentUser == null) {
            return Collections.emptyList();
        }

        // 预提取标签
        scoreCalculator.preExtractTagsForNeeds(needs);

        // 计算 TOPSIS
        List<TopsisResult> topsisResults = calculateTopsisForSupply(supply, needs, currentUser);

        // 转换为 MatchResultDTO
        List<MatchResultDTO> results = new ArrayList<>();
        for (TopsisResult tr : topsisResults) {
            Need need = needs.stream().filter(n -> n.getId().equals(tr.getPostId())).findFirst().orElse(null);
            if (need != null) {
                // 供给匹配需求：源帖子是 supply，目标帖子是 need
                MatchResultDTO dto = buildMatchResultDTO(need, supply, currentUser, tr, false);
                results.add(dto);
            }
        }

        // 缓存结果
        matchCache.put(cacheKey, new CacheEntry(results, LocalDateTime.now().plusHours(CACHE_TTL_HOURS)));

        return results.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 为需求计算 TOPSIS 结果
     */
    private List<TopsisResult> calculateTopsisForNeed(Need need, List<Supply> supplies, User currentUser) {
        int n = supplies.size();
        if (n == 0) return Collections.emptyList();

        double[][] decisionMatrix = new double[n][DIMENSIONS.size()];

        for (int i = 0; i < n; i++) {
            Supply supply = supplies.get(i);
            User publisher = userRepository.findById(supply.getUserId().longValue()).orElse(null);

            // 类别匹配
            double categoryScore = scoreCalculator.calculateCategorySimilarityScore(
                    need.getCategory(), supply.getCategory());

            // 标签匹配
            double tagScore = scoreCalculator.calculateTagSimilarityScore(
                    need.getTags(), supply.getTags(),
                    need.getTitle(), need.getContent(),
                    supply.getTitle(), supply.getContent());

            // AI关键词匹配
            double keywordScore = scoreCalculator.calculateKeywordScoreForNeedSupply(need, supply);

            // 背景匹配
            double backgroundScore = 0.1;
            if (publisher != null) {
                backgroundScore = scoreCalculator.calculateBackgroundScore(currentUser, publisher);
            }

            decisionMatrix[i][0] = categoryScore;
            decisionMatrix[i][1] = tagScore;
            decisionMatrix[i][2] = keywordScore;
            decisionMatrix[i][3] = backgroundScore;
        }

        return calculateTopsisFromMatrix(decisionMatrix, supplies, "supply");
    }

    /**
     * 为供给计算 TOPSIS 结果
     */
    private List<TopsisResult> calculateTopsisForSupply(Supply supply, List<Need> needs, User currentUser) {
        int n = needs.size();
        if (n == 0) return Collections.emptyList();

        double[][] decisionMatrix = new double[n][DIMENSIONS.size()];

        for (int i = 0; i < n; i++) {
            Need need = needs.get(i);
            User publisher = userRepository.findById(need.getUserId().longValue()).orElse(null);

            // 类别匹配
            double categoryScore = scoreCalculator.calculateCategorySimilarityScore(
                    supply.getCategory(), need.getCategory());

            // 标签匹配
            double tagScore = scoreCalculator.calculateTagSimilarityScore(
                    supply.getTags(), need.getTags(),
                    supply.getTitle(), supply.getContent(),
                    need.getTitle(), need.getContent());

            // AI关键词匹配
            double keywordScore = scoreCalculator.calculateKeywordScoreForNeedSupply(need, supply);

            // 背景匹配
            double backgroundScore = 0.1;
            if (publisher != null) {
                backgroundScore = scoreCalculator.calculateBackgroundScore(currentUser, publisher);
            }

            decisionMatrix[i][0] = categoryScore;
            decisionMatrix[i][1] = tagScore;
            decisionMatrix[i][2] = keywordScore;
            decisionMatrix[i][3] = backgroundScore;
        }

        return calculateTopsisFromMatrix(decisionMatrix, needs, "need");
    }

    /**
     * 从决策矩阵计算四维加权结果。方法名为历史命名；当前未计算标准 TOPSIS 理想解距离。
     */
    private List<TopsisResult> calculateTopsisFromMatrix(double[][] matrix, List<?> posts, String postType) {
        int n = posts.size();
        if (n == 0) return Collections.emptyList();

        // 计算加权分数
        double[] weightedScores = new double[n];
        for (int i = 0; i < n; i++) {
            double score = 0;
            for (int j = 0; j < DIMENSIONS.size(); j++) {
                score += matrix[i][j] * DIMENSIONS.get(j).getWeight();
            }
            weightedScores[i] = score;
        }

        // 构建结果
        List<TopsisResult> results = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            TopsisResult result = new TopsisResult();
            Object post = posts.get(i);
            
            if (post instanceof Supply) {
                result.setPostId(((Supply) post).getId());
            } else if (post instanceof Need) {
                result.setPostId(((Need) post).getId());
            }
            
            result.setPostType(postType);
            result.setCloseness(weightedScores[i]);
            result.setDistanceToIdeal(1.0 - weightedScores[i]);
            result.setDistanceToNegativeIdeal(weightedScores[i]);
            result.setDimensionScores(matrix[i].clone());
            result.setRawScores(matrix[i].clone());
            results.add(result);
        }

        // 排序
        results.sort((a, b) -> Double.compare(b.getCloseness(), a.getCloseness()));
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setRank(i + 1);
        }

        return results;
    }

    /**
     * 计算单个匹配分数
     */
    private MatchResultDTO calculateMatchScore(Need need, Supply supply, User currentUser) {
        double[][] matrix = new double[1][DIMENSIONS.size()];

        User publisher = userRepository.findById(supply.getUserId().longValue()).orElse(null);

        matrix[0][0] = scoreCalculator.calculateCategorySimilarityScore(need.getCategory(), supply.getCategory());
        matrix[0][1] = scoreCalculator.calculateTagSimilarityScore(
                need.getTags(), supply.getTags(),
                need.getTitle(), need.getContent(),
                supply.getTitle(), supply.getContent());
        matrix[0][2] = scoreCalculator.calculateKeywordScoreForNeedSupply(need, supply);
        matrix[0][3] = publisher != null ? scoreCalculator.calculateBackgroundScore(currentUser, publisher) : 0.1;

        TopsisResult tr = new TopsisResult();
        tr.setPostId(supply.getId());
        tr.setPostType("supply");
        tr.setDimensionScores(matrix[0]);
        tr.setRawScores(matrix[0]);

        double score = 0;
        for (int j = 0; j < DIMENSIONS.size(); j++) {
            score += matrix[0][j] * DIMENSIONS.get(j).getWeight();
        }
        tr.setCloseness(score);

        return buildMatchResultDTO(need, supply, currentUser, tr);
    }

    /**
     * 构建 MatchResultDTO
     * @param need 需求帖子
     * @param supply 供给帖子
     * @param currentUser 当前用户
     * @param tr TOPSIS结果
     * @return 匹配结果DTO
     */
    private MatchResultDTO buildMatchResultDTO(Need need, Supply supply, User currentUser, TopsisResult tr) {
        // 默认情况：需求匹配供给，源帖子是 need
        return buildMatchResultDTO(need, supply, currentUser, tr, true);
    }

    /**
     * 构建 MatchResultDTO（支持两种匹配方向）
     * @param need 需求帖子
     * @param supply 供给帖子
     * @param currentUser 当前用户
     * @param tr TOPSIS结果
     * @param isSourceNeed true表示源帖子是需求，false表示源帖子是供给
     * @return 匹配结果DTO
     */
    private MatchResultDTO buildMatchResultDTO(Need need, Supply supply, User currentUser, TopsisResult tr, boolean isSourceNeed) {
        MatchResultDTO dto = new MatchResultDTO();
        
        if (isSourceNeed) {
            // 需求匹配供给：目标帖子是 supply，源帖子是 need
            dto.setPostId(supply.getId());
            dto.setPostType("supply");
            dto.setTitle(supply.getTitle());
            dto.setContent(supply.getContent());
            dto.setCategory(supply.getCategory());
            dto.setTags(supply.getTagList());
            dto.setAiKeywords(supply.getAiKeywordList());
            dto.setCreatedAt(supply.getCreatedAt());
            
            // 源帖子信息（用户的需求）
            dto.setSourcePostId(need.getId());
            dto.setSourcePostTitle(need.getTitle());
            dto.setSourcePostContent(need.getContent());
            dto.setSourcePostTags(need.getTagList());
            dto.setSourcePostCategory(need.getCategory());
            dto.setSourcePostType("need");
        } else {
            // 供给匹配需求：目标帖子是 need，源帖子是 supply
            dto.setPostId(need.getId());
            dto.setPostType("need");
            dto.setTitle(need.getTitle());
            dto.setContent(need.getContent());
            dto.setCategory(need.getCategory());
            dto.setTags(need.getTagList());
            dto.setAiKeywords(need.getAiKeywordList());
            dto.setCreatedAt(need.getCreatedAt());
            
            // 源帖子信息（用户的供给）
            dto.setSourcePostId(supply.getId());
            dto.setSourcePostTitle(supply.getTitle());
            dto.setSourcePostContent(supply.getContent());
            dto.setSourcePostTags(supply.getTagList());
            dto.setSourcePostCategory(supply.getCategory());
            dto.setSourcePostType("supply");
        }

        // 匹配分数
        int matchScore = (int) (tr.getCloseness() * 100);
        matchScore = Math.max(matchScore, 20); // 最低 20%
        dto.setMatchScore(matchScore);
        
        // AI匹配描述
        String aiMatchDesc = generateAiMatchDescription(tr.getRawScores(), need, supply);
        dto.setAiMatchDescription(aiMatchDesc);

        // 发布者信息（目标帖子的发布者）
        Integer publisherId = isSourceNeed ? supply.getUserId() : need.getUserId();
        User publisher = userRepository.findById(publisherId.longValue()).orElse(null);
        if (publisher != null) {
            MatchResultDTO.PublisherDTO publisherDTO = new MatchResultDTO.PublisherDTO();
            publisherDTO.setId(publisher.getId());
            publisherDTO.setNickname(publisher.getNickname());
            publisherDTO.setAvatar(publisher.getAvatar());
            publisherDTO.setCollege(publisher.getCollege());
            publisherDTO.setGraduationYear(publisher.getGraduationYear());
            publisherDTO.setCompany(publisher.getCompany());
            publisherDTO.setPosition(publisher.getPosition());
            publisherDTO.setStatus(publisher.getStatus() != null ? publisher.getStatus().name() : null);
            publisherDTO.setIsVerified(publisher.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            dto.setPublisher(publisherDTO);
        }

        // TOPSIS 信息
        MatchResultDTO.TopsisInfoDTO topsisInfo = new MatchResultDTO.TopsisInfoDTO();
        topsisInfo.setCloseness(tr.getCloseness());
        topsisInfo.setDistanceToIdeal(tr.getDistanceToIdeal());
        topsisInfo.setDistanceToNegativeIdeal(tr.getDistanceToNegativeIdeal());
        topsisInfo.setRank(tr.getRank());
        topsisInfo.setDimensionScores(buildDimensionScores(tr.getRawScores()));
        dto.setTopsisInfo(topsisInfo);

        // 匹配原因
        List<String> reasons = generateMatchReasons(tr.getRawScores(), need, supply, currentUser, publisher);
        dto.setMatchReasons(reasons);

        return dto;
    }

    /**
     * 构建维度分数 Map
     */
    private Map<String, Double> buildDimensionScores(double[] scores) {
        Map<String, Double> dimensionScores = new HashMap<>();
        for (int i = 0; i < DIMENSIONS.size() && i < scores.length; i++) {
            dimensionScores.put(DIMENSIONS.get(i).getName(), scores[i]);
        }
        return dimensionScores;
    }

    /**
     * 生成匹配原因
     */
    private List<String> generateMatchReasons(double[] scores, Need need, Supply supply, User currentUser, User publisher) {
        List<String> reasons = new ArrayList<>();

        for (int i = 0; i < DIMENSIONS.size() && i < scores.length; i++) {
            TopsisDimension dim = DIMENSIONS.get(i);
            double score = scores[i];
            int percentage = (int) (score * 100);

            if (dim.getName().equals("类别匹配")) {
                if (score >= 0.8) {
                    reasons.add("类别匹配 " + percentage + "%：双方都是「" + (need.getCategory() != null ? need.getCategory() : "无") + "」类别");
                } else if (score >= 0.5) {
                    reasons.add("类别匹配 " + percentage + "%：类别相关");
                } else if (score > 0) {
                    reasons.add("类别匹配 " + percentage + "%：类别部分相关");
                }
            } else if (dim.getName().equals("标签匹配")) {
                if (score >= 0.8) {
                    reasons.add("标签匹配 " + percentage + "%：标签高度重合");
                } else if (score >= 0.5) {
                    reasons.add("标签匹配 " + percentage + "%：标签部分匹配");
                } else if (score > 0) {
                    reasons.add("标签匹配 " + percentage + "%：标签少量匹配");
                }
            } else if (dim.getName().equals("AI关键词匹配")) {
                if (score >= 0.8) {
                    reasons.add("AI关键词匹配 " + percentage + "%：内容语义高度相关");
                } else if (score >= 0.5) {
                    reasons.add("AI关键词匹配 " + percentage + "%：内容语义部分相关");
                } else if (score > 0) {
                    reasons.add("AI关键词匹配 " + percentage + "%：内容语义少量相关");
                }
            } else if (dim.getName().equals("背景匹配")) {
                if (publisher != null && currentUser != null) {
                    if (publisher.getCollege() != null && currentUser.getCollege() != null 
                            && publisher.getCollege().equals(currentUser.getCollege())) {
                        reasons.add("背景匹配：同学院校友");
                    }
                    if (publisher.getCompany() != null && currentUser.getCompany() != null 
                            && publisher.getCompany().equals(currentUser.getCompany())) {
                        reasons.add("背景匹配：同公司校友");
                    }
                }
            }
        }

        if (reasons.isEmpty()) {
            reasons.add("内容相关");
        }

        return reasons;
    }

    /**
     * 生成AI匹配描述
     * 分析帖子的实际内容，而非技术性的标签匹配度
     */
    private String generateAiMatchDescription(double[] scores, Need need, Supply supply) {
        StringBuilder desc = new StringBuilder();
        
        double categoryScore = scores.length > 0 ? scores[0] : 0;
        double tagScore = scores.length > 1 ? scores[1] : 0;
        double keywordScore = scores.length > 2 ? scores[2] : 0;
        double backgroundScore = scores.length > 3 ? scores[3] : 0;
        
        int totalScore = (int) ((categoryScore * 0.20 + tagScore * 0.40 + keywordScore * 0.30 + backgroundScore * 0.10) * 100);
        
        String needTitle = need.getTitle() != null ? need.getTitle() : "需求";
        String supplyTitle = supply.getTitle() != null ? supply.getTitle() : "供给";
        String needContent = need.getContent() != null ? need.getContent() : "";
        String supplyContent = supply.getContent() != null ? supply.getContent() : "";
        
        // 第一部分：匹配原因分析 - 分析帖子的核心内容
        desc.append("【匹配分析】");
        if (totalScore >= 80) {
            desc.append("你的「").append(needTitle).append("」需求与对方的「").append(supplyTitle).append("」高度契合。");
        } else if (totalScore >= 60) {
            desc.append("你的「").append(needTitle).append("」需求与对方的「").append(supplyTitle).append("」存在较好的合作潜力。");
        } else if (totalScore >= 40) {
            desc.append("你的「").append(needTitle).append("」需求与对方的「").append(supplyTitle).append("」有一定关联，值得进一步了解。");
        } else {
            desc.append("你的「").append(needTitle).append("」需求与对方的「").append(supplyTitle).append("」可能存在潜在的合作机会。");
        }
        
        // 补充内容相关性说明
        if (keywordScore >= 0.6) {
            desc.append("双方描述的内容存在较多共同关注点。");
        } else if (keywordScore >= 0.4) {
            desc.append("双方描述的内容有一定相关性。");
        }
        
        // 第二部分：项目优势 - 分析对方能提供什么
        desc.append("【项目优势】");
        List<String> advantages = new ArrayList<>();
        
        // 分析供给方的具体优势
        if (supplyContent.length() > 100) {
            advantages.add("对方描述较为详细，提供了充分的信息");
        }
        if (keywordScore >= 0.5 && supplyContent.length() > 50) {
            advantages.add("对方提供的服务/资源与你的需求方向一致");
        }
        if (backgroundScore >= 0.5) {
            advantages.add("对方背景与你相近，沟通合作更顺畅");
        }
        // 从关联的用户信息中获取公司信息
        User supplyUser = userRepository.findById(supply.getUserId().longValue()).orElse(null);
        if (supplyUser != null && supplyUser.getCompany() != null && !supplyUser.getCompany().isEmpty()) {
            advantages.add("对方有明确的职业背景");
        }
        
        if (advantages.isEmpty()) {
            advantages.add("对方表达了明确的合作意向");
        }
        desc.append(String.join("；", advantages.subList(0, Math.min(2, advantages.size())))).append("。");
        
        // 第三部分：注意事项 - 分析需要确认的事项
        desc.append("【注意事项】");
        List<String> limitations = new ArrayList<>();
        
        // 分析可能存在的不足
        if (supplyContent.length() < 50) {
            limitations.add("对方描述较简略，建议进一步了解具体服务内容和条件");
        }
        if (keywordScore < 0.5) {
            limitations.add("双方内容相关性有限，建议确认是否真正匹配你的需求");
        }
        if (needContent.length() < 50) {
            limitations.add("建议你补充更详细的需求描述，便于对方精准对接");
        }
        if (backgroundScore < 0.3) {
            limitations.add("双方背景差异较大，建议提前沟通合作方式");
        }
        
        if (limitations.isEmpty()) {
            limitations.add("建议在对接时确认具体合作细节、时间安排和预期成果");
        }
        desc.append(String.join("；", limitations.subList(0, Math.min(2, limitations.size())))).append("。");
        
        return desc.toString();
    }

    /**
     * 转换 Need 到 MatchDTO
     */
    private MatchDTO convertNeedToMatchDTO(Need need) {
        MatchDTO dto = new MatchDTO();
        dto.setPostId(need.getId());
        dto.setPostType("need");
        dto.setTitle(need.getTitle());
        
        String content = need.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentSummary(content.substring(0, 100) + "...");
        } else {
            dto.setContentSummary(content);
        }
        
        dto.setMatchScore(0); // 关键词搜索不计算分数
        dto.setPrimaryMatchReason("关键词匹配");
        dto.setCategory(need.getCategory());
        dto.setTags(need.getTagList());
        dto.setCreatedAt(need.getCreatedAt());

        userRepository.findById(need.getUserId().longValue()).ifPresent(user -> {
            dto.setPublisherNickname(user.getNickname());
            dto.setPublisherAvatar(user.getAvatar());
        });

        return dto;
    }

    /**
     * 转换 Supply 到 MatchDTO
     */
    private MatchDTO convertSupplyToMatchDTO(Supply supply) {
        MatchDTO dto = new MatchDTO();
        dto.setPostId(supply.getId());
        dto.setPostType("supply");
        dto.setTitle(supply.getTitle());
        
        String content = supply.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentSummary(content.substring(0, 100) + "...");
        } else {
            dto.setContentSummary(content);
        }
        
        dto.setMatchScore(0);
        dto.setPrimaryMatchReason("关键词匹配");
        dto.setCategory(supply.getCategory());
        dto.setTags(supply.getTagList());
        dto.setCreatedAt(supply.getCreatedAt());

        userRepository.findById(supply.getUserId().longValue()).ifPresent(user -> {
            dto.setPublisherNickname(user.getNickname());
            dto.setPublisherAvatar(user.getAvatar());
        });

        return dto;
    }

    /**
     * 获取缓存状态
     */
    public Map<String, Object> getCacheStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("cacheSize", matchCache.size());
        
        List<Map<String, Object>> entries = new ArrayList<>();
        matchCache.forEach((key, value) -> {
            Map<String, Object> entry = new HashMap<>();
            entry.put("key", key);
            entry.put("resultCount", value.getResults().size());
            entry.put("expireAt", value.getExpireAt());
            entry.put("isExpired", value.isExpired());
            entries.add(entry);
        });
        status.put("entries", entries);
        
        return status;
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        matchCache.clear();
        scoreCalculator.clearCache();
        log.info("Match cache cleared");
    }

    /**
     * 清除特定用户的缓存
     */
    public void clearUserCache(Long userId) {
        matchCache.keySet().removeIf(key -> {
            // 移除与该用户相关的缓存
            return key.startsWith("need_") || key.startsWith("supply_");
        });
        log.info("Cache cleared for user: {}", userId);
    }
}
