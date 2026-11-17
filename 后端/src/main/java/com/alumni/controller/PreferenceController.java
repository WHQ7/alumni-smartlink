package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.*;
import com.alumni.service.PreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 用户偏好控制器
 */
@RestController
@RequestMapping("/preferences")
@RequiredArgsConstructor
@Slf4j
public class PreferenceController {

    private final PreferenceService preferenceService;

    /**
     * 获取用户偏好
     * GET /api/preferences
     */
    @GetMapping
    public ResponseEntity<Result<UserPreferenceResponseDTO>> getPreference(
            @AuthenticationPrincipal Long userId) {
        log.info("获取用户偏好: userId={}", userId);
        UserPreferenceResponseDTO preference = preferenceService.getFullPreference(userId);
        return ResponseEntity.ok(Result.success(preference));
    }

    /**
     * 更新用户偏好
     * PUT /api/preferences
     */
    @PutMapping
    public ResponseEntity<Result<UserPreferenceResponseDTO>> updatePreference(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PreferenceUpdateRequest request) {
        log.info("更新用户偏好: userId={}", userId);
        preferenceService.updatePreference(userId, request);
        UserPreferenceResponseDTO preference = preferenceService.getFullPreference(userId);
        return ResponseEntity.ok(Result.success("偏好更新成功", preference));
    }

    /**
     * 更新长期偏好
     * PUT /api/preferences/long-term
     */
    @PutMapping("/long-term")
    public ResponseEntity<Result<UserPreferenceResponseDTO>> updateLongTermPreference(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody LongTermPreferenceDTO dto) {
        log.info("更新长期偏好: userId={}", userId);
        UserPreferenceResponseDTO preference = preferenceService.updateLongTermPreference(userId, dto);
        return ResponseEntity.ok(Result.success("长期偏好更新成功", preference));
    }

    /**
     * 重新计算偏好
     * POST /api/preferences/recalculate
     */
    @PostMapping("/recalculate")
    public ResponseEntity<Result<Map<String, String>>> recalculatePreference(
            @AuthenticationPrincipal Long userId) {
        log.info("重新计算偏好: userId={}", userId);
        preferenceService.recalculatePreference(userId);
        return ResponseEntity.ok(Result.success("偏好重新计算完成"));
    }

    /**
     * 获取探索建议
     * GET /api/preferences/explore
     */
    @GetMapping("/explore")
    public ResponseEntity<Result<ExplorationDTO>> getExplorationSuggestions(
            @AuthenticationPrincipal Long userId) {
        log.info("获取探索建议: userId={}", userId);
        ExplorationDTO exploration = preferenceService.getExplorationSuggestions(userId);
        return ResponseEntity.ok(Result.success(exploration));
    }

    /**
     * 记录探索反馈
     * POST /api/preferences/explore
     */
    @PostMapping("/explore")
    public ResponseEntity<Result<Map<String, String>>> recordExplorationFeedback(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, Object> request) {
        Long categoryId = Long.valueOf(request.get("categoryId").toString());
        boolean interested = Boolean.TRUE.equals(request.get("interested"));
        log.info("记录探索反馈: userId={}, categoryId={}, interested={}", userId, categoryId, interested);
        preferenceService.recordExplorationFeedback(userId, categoryId, interested);
        return ResponseEntity.ok(Result.success("反馈已记录"));
    }

    /**
     * AI诊断
     * POST /api/preferences/ai-diagnosis
     */
    @PostMapping("/ai-diagnosis")
    public ResponseEntity<Result<AIDiagnosisDTO>> performAIDiagnosis(
            @AuthenticationPrincipal Long userId) {
        log.info("执行AI诊断: userId={}", userId);
        AIDiagnosisDTO diagnosis = preferenceService.performAIDiagnosis(userId);
        return ResponseEntity.ok(Result.success("AI诊断完成", diagnosis));
    }
}
