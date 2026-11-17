package com.alumni.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alumni.common.Result;
import com.alumni.dto.KeywordExtractionResultDTO;
import com.alumni.dto.MatchDTO;
import com.alumni.dto.MatchResultDTO;
import com.alumni.entity.Match;
import com.alumni.entity.enums.MatchStatus;
import com.alumni.repository.MatchRepository;
import com.alumni.service.MatchService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * 智能匹配控制器
 * 提供匹配相关的 API 接口
 */
@Slf4j
@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final MatchRepository matchRepository;

    /**
     * 获取推荐匹配
     * 基于用户发布的帖子进行智能匹配
     * 
     * @param userId 当前用户ID
     * @param limit 返回数量限制（默认20）
     * @param forceRefresh 是否强制刷新缓存
     * @param type 匹配类型（demand/supply）
     * @return 匹配结果列表
     */
    @GetMapping("/recommend")
    public Result<List<MatchResultDTO>> getRecommendations(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "false") boolean forceRefresh,
            @RequestParam(required = false) String type) {
        
        log.info("Getting recommendations for user: {}, limit: {}, forceRefresh: {}, type: {}", userId, limit, forceRefresh, type);
        
        List<MatchResultDTO> recommendations = matchService.getRecommendations(userId, limit, forceRefresh, type);
        return Result.success(recommendations);
    }

    /**
     * 流式推荐（SSE）
     * 实时推送匹配结果
     * 
     * @param userId 当前用户ID
     * @param limit 返回数量限制
     * @param forceRefresh 是否强制刷新缓存
     * @param type 匹配类型（demand/supply）
     * @return SSE 事件流
     */
    @GetMapping(value = "/recommend/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> streamRecommendations(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "false") boolean forceRefresh,
            @RequestParam(required = false) String type) {
        
        log.info("Streaming recommendations for user: {}, limit: {}, forceRefresh: {}, type: {}", userId, limit, forceRefresh, type);
        
        List<MatchResultDTO> recommendations = matchService.getRecommendations(userId, limit, forceRefresh, type);
        
        Flux<ServerSentEvent<Object>> matchEvents = Flux.fromIterable(recommendations)
                .index((index, match) -> ServerSentEvent.<Object>builder()
                        .id(String.valueOf(index))
                        .event("match")
                        .data(match)
                        .build());
        
        ServerSentEvent<Object> completeEvent = ServerSentEvent.<Object>builder()
                .event("complete")
                .data("{\"done\":true}")
                .build();
        
        return matchEvents.concatWith(Flux.just(completeEvent));
    }

    /**
     * 分析特定匹配
     * 分析用户帖子与特定帖子的匹配度
     * 
     * @param userId 当前用户ID
     * @param postId 目标帖子ID
     * @param postType 目标帖子类型（need/supply）
     * @return 匹配详情
     */
    @GetMapping("/analyze/{postId}")
    public Result<MatchResultDTO> analyzeMatch(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer postId,
            @RequestParam String postType) {
        
        log.info("Analyzing match for user: {}, postId: {}, postType: {}", userId, postId, postType);
        
        MatchResultDTO result = matchService.analyzeMatch(userId, postId, postType);
        return Result.success(result);
    }

    /**
     * AI关键词提取
     * 使用DeepSeek AI从用户输入中提取关键词
     * 
     * @param request 请求体 {keyword: 用户输入的描述文本}
     * @return 提取的关键词列表
     */
    @PostMapping("/auto")
    public Result<KeywordExtractionResultDTO> extractKeywords(@RequestBody Map<String, String> request) {
        String keyword = request.get("keyword");
        
        log.info("Extracting keywords from: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.error(400, "关键词不能为空");
        }
        
        KeywordExtractionResultDTO result = matchService.extractKeywordsFromText(keyword.trim());
        return Result.success(result);
    }

    /**
     * 获取缓存状态
     * 
     * @return 缓存状态信息
     */
    @GetMapping("/cache")
    public Result<Map<String, Object>> getCacheStatus() {
        Map<String, Object> status = matchService.getCacheStatus();
        return Result.success(status);
    }

    /**
     * 清除缓存
     * 
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @DeleteMapping("/cache")
    public Result<String> clearCache(@AuthenticationPrincipal Long userId) {
        log.info("Clearing cache for user: {}", userId);
        
        matchService.clearUserCache(userId);
        return Result.success("缓存已清除");
    }

    /**
     * 记录撮合
     * POST /api/match/record
     * 
     * @param userId 当前用户ID
     * @param request 撮合请求 {demandId, supplyId}
     * @return 撮合记录
     */
    @PostMapping("/record")
    public ResponseEntity<Result<Map<String, Object>>> recordMatch(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, Object> request) {
        
        Long demandId = request.get("demandId") != null ? Long.valueOf(request.get("demandId").toString()) : null;
        Long supplyId = request.get("supplyId") != null ? Long.valueOf(request.get("supplyId").toString()) : null;
        
        log.info("记录撮合: userId={}, demandId={}, supplyId={}", userId, demandId, supplyId);
        
        if (demandId == null || supplyId == null) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "需求ID和供给ID不能为空"));
        }
        
        Match match = Match.builder()
                .demandUserId(userId)
                .supplyUserId(supplyId)
                .demandPostId(demandId)
                .supplyPostId(supplyId)
                .status(MatchStatus.pending)
                .build();
        
        match = matchRepository.save(match);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", match.getId());
        result.put("demandId", demandId);
        result.put("supplyId", supplyId);
        result.put("status", match.getStatus().name());
        result.put("createdAt", match.getCreatedAt());
        
        return ResponseEntity.ok(Result.success("撮合记录创建成功", result));
    }

    /**
     * 获取撮合总数
     * GET /api/match/total
     * 
     * @param userId 当前用户ID
     * @return 撮合总数
     */
    @GetMapping("/total")
    public ResponseEntity<Result<Map<String, Object>>> getMatchTotal(
            @AuthenticationPrincipal Long userId) {
        
        log.info("获取撮合总数: userId={}", userId);
        
        List<Match> matches = matchRepository.findByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", matches.size());
        result.put("asDemand", matches.stream().filter(m -> m.getDemandUserId().equals(userId)).count());
        result.put("asSupply", matches.stream().filter(m -> m.getSupplyUserId().equals(userId)).count());
        
        return ResponseEntity.ok(Result.success(result));
    }
}
