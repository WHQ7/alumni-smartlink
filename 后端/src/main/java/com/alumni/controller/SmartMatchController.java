package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.MatchResultDTO;
import com.alumni.service.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 智能匹配控制器（移动端兼容）
 * 路径：/api/smart-match
 */
@RestController
@RequestMapping("/smart-match")
@RequiredArgsConstructor
@Slf4j
public class SmartMatchController {

    private final MatchService matchService;

    /**
     * 获取智能匹配结果
     * GET /api/smart-match
     * @param forceRefresh 是否强制刷新缓存
     */
    @GetMapping
    public ResponseEntity<Result<List<MatchResultDTO>>> getSmartMatch(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "false") boolean forceRefresh) {
        
        log.info("获取智能匹配结果: userId={}, limit={}, forceRefresh={}", userId, limit, forceRefresh);
        
        List<MatchResultDTO> recommendations = matchService.getRecommendations(userId, limit, forceRefresh, null);
        return ResponseEntity.ok(Result.success(recommendations));
    }
}
