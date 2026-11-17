package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.AIChatRequest;
import com.alumni.dto.AIChatResponse;
import com.alumni.dto.AIDiagnosisDTO;
import com.alumni.dto.KeywordExtractionRequest;
import com.alumni.dto.TagGenerationRequest;
import com.alumni.dto.MatchDescriptionRequest;
import com.alumni.service.DeepSeekService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Slf4j
public class AIController {

    private final DeepSeekService deepSeekService;

    @PostMapping("/chat")
    public ResponseEntity<Result<AIChatResponse>> chat(@RequestBody AIChatRequest request) {
        log.info("AI chat request: {}", request.getMessage());
        try {
            String response = deepSeekService.chatWithAssistant(request.getMessage(), request.getContext());
            if (response == null) {
                log.warn("AI chat returned null response");
                AIChatResponse chatResponse = new AIChatResponse();
                chatResponse.setResponse("抱歉，AI服务暂时不可用，请稍后再试。");
                return ResponseEntity.ok(Result.success(chatResponse));
            }
            AIChatResponse chatResponse = new AIChatResponse();
            chatResponse.setResponse(response);
            return ResponseEntity.ok(Result.success(chatResponse));
        } catch (Exception e) {
            log.error("AI chat error: {}", e.getMessage(), e);
            AIChatResponse chatResponse = new AIChatResponse();
            chatResponse.setResponse("抱歉，处理您的请求时出现错误，请稍后再试。");
            return ResponseEntity.ok(Result.success(chatResponse));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Result<Map<String, Object>>> healthCheck() {
        log.info("AI service health check");
        Map<String, Object> health = new HashMap<>();
        
        try {
            String testResponse = deepSeekService.chat("You are a health check assistant.", "Reply with 'OK' only.");
            boolean isHealthy = testResponse != null && !testResponse.isEmpty();
            
            health.put("status", isHealthy ? "healthy" : "unhealthy");
            health.put("aiService", isHealthy ? "connected" : "disconnected");
            health.put("timestamp", java.time.LocalDateTime.now());
            
            if (isHealthy) {
                log.info("AI service health check passed");
                return ResponseEntity.ok(Result.success(health));
            } else {
                log.warn("AI service health check failed: empty response");
                return ResponseEntity.ok(Result.success(health));
            }
        } catch (Exception e) {
            log.error("AI service health check failed: {}", e.getMessage());
            health.put("status", "unhealthy");
            health.put("aiService", "error");
            health.put("error", e.getMessage());
            health.put("timestamp", java.time.LocalDateTime.now());
            return ResponseEntity.ok(Result.success(health));
        }
    }

    @PostMapping("/keywords")
    public ResponseEntity<Result<List<String>>> extractKeywords(@RequestBody KeywordExtractionRequest request) {
        log.info("Extracting keywords from: {} {}", request.getTitle(), request.getDescription());
        List<String> keywords = deepSeekService.extractKeywordsList(request.getTitle(), request.getDescription());
        return ResponseEntity.ok(Result.success(keywords));
    }

    @PostMapping("/tags")
    public ResponseEntity<Result<List<String>>> generateTags(@RequestBody TagGenerationRequest request) {
        log.info("Generating tags for: {} {}", request.getTitle(), request.getDescription());
        String tagsStr = deepSeekService.generateTags(request.getTitle(), request.getCategory(), request.getDescription());
        List<String> tags = List.of(tagsStr.split(","));
        return ResponseEntity.ok(Result.success(tags));
    }

    @PostMapping("/match-description")
    public ResponseEntity<Result<String>> generateMatchDescription(@RequestBody MatchDescriptionRequest request) {
        log.info("Generating match description");
        String description = deepSeekService.generateMatchmakingDescription(
                request.getSourceTitle(), request.getSourceCategory(), request.getSourceTags(), request.getSourceDescription(),
                request.getTargetTitle(), request.getTargetCategory(), request.getTargetTags(), request.getTargetDescription(),
                request.getMatchScore() != null ? request.getMatchScore() : 50);
        return ResponseEntity.ok(Result.success(description));
    }

    @PostMapping("/diagnosis")
    public ResponseEntity<Result<AIDiagnosisDTO>> performAIDiagnosis() {
        log.info("Performing AI diagnosis");
        AIDiagnosisDTO diagnosis = new AIDiagnosisDTO(
                List.of("暂无数据"),
                List.of("请先发布一些需求或供给，以便我们分析您的兴趣"),
                List.of(),
                List.of(),
                java.time.LocalDateTime.now()
        );
        return ResponseEntity.ok(Result.success(diagnosis));
    }
}
