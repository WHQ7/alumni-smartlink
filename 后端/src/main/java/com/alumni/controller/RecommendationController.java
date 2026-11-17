package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.RecommendationReasonDTO;
import com.alumni.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 推荐控制器
 */
@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * 获取推荐列表
     * GET /api/recommendations
     * @param userId 当前用户ID
     * @param type 类型：demand（需求）或 supply（供给）
     * @param limit 数量限制
     */
    @GetMapping
    public ResponseEntity<Result<List<RecommendationService.RecommendedPost>>> getRecommendations(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "demand") String type,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("获取推荐列表: userId={}, type={}, limit={}", userId, type, limit);
        List<RecommendationService.RecommendedPost> recommendations =
                recommendationService.getRecommendations(userId, type, limit);
        return ResponseEntity.ok(Result.success(recommendations));
    }

    /**
     * 获取推荐详情（带分数）
     * GET /api/recommendations/detail
     * @param userId 当前用户ID
     * @param type 类型：demand（需求）或 supply（供给）
     * @param limit 数量限制
     */
    @GetMapping("/detail")
    public ResponseEntity<Result<Map<String, Object>>> getRecommendationsWithScores(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "demand") String type,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("获取推荐详情: userId={}, type={}, limit={}", userId, type, limit);
        Map<String, Object> result = recommendationService.getRecommendationWithScores(userId, type, limit);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取推荐理由
     * GET /api/recommendations/reasons/{postId}
     * @param userId 当前用户ID
     * @param postId 帖子ID
     */
    @GetMapping("/reasons/{postId}")
    public ResponseEntity<Result<RecommendationReasonDTO>> getRecommendationReason(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long postId) {
        log.info("获取推荐理由: userId={}, postId={}", userId, postId);
        RecommendationReasonDTO reason = recommendationService.getRecommendationReason(userId, postId);
        if (reason == null) {
            return ResponseEntity.ok(Result.notFound("帖子不存在"));
        }
        return ResponseEntity.ok(Result.success(reason));
    }
}
