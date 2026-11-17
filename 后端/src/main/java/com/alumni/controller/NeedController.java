package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.NeedCreateRequest;
import com.alumni.dto.NeedDTO;
import com.alumni.dto.NeedUpdateRequest;
import com.alumni.service.NeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 需求控制器
 * 处理需求的 CRUD 请求
 */
@RestController
@RequestMapping("/need")
@RequiredArgsConstructor
@Slf4j
public class NeedController {

    private final NeedService needService;

    /**
     * 获取所有需求列表（支持分页）
     * GET /api/need/all
     * @param page 页码（默认0）
     * @param size 每页大小（默认10）
     * @param category 分类（可选）
     * @param status 状态（可选）
     * @return 需求列表
     */
    @GetMapping("/all")
    public ResponseEntity<Result<Map<String, Object>>> getAllNeeds(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        log.info("获取需求列表: page={}, size={}, category={}, status={}", page, size, category, status);
        Map<String, Object> result = needService.getNeedList(page, size, category, status);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取当前用户的需求列表
     * GET /api/need/user
     * @param userId 当前用户ID
     * @param page 页码（默认0）
     * @param size 每页大小（默认10）
     * @return 用户的需求列表
     */
    @GetMapping("/user")
    public ResponseEntity<Result<Map<String, Object>>> getUserNeeds(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取用户需求列表: userId={}, page={}, size={}", userId, page, size);
        Map<String, Object> result = needService.getUserNeedList(userId, page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取需求详情
     * GET /api/need/{id}
     * @param id 需求ID
     * @return 需求详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Result<NeedDTO>> getNeedById(@PathVariable Integer id) {
        log.info("获取需求详情: needId={}", id);
        NeedDTO need = needService.getNeedById(id);
        return ResponseEntity.ok(Result.success(need));
    }

    /**
     * 创建需求
     * POST /api/need
     * @param request 创建请求
     * @param userId 当前用户ID
     * @return 创建的需求
     */
    @PostMapping
    public ResponseEntity<Result<NeedDTO>> createNeed(
            @Valid @RequestBody NeedCreateRequest request,
            @AuthenticationPrincipal Long userId) {
        log.info("创建需求: userId={}, title={}", userId, request.getTitle());
        NeedDTO need = needService.createNeed(request, userId);
        return ResponseEntity.ok(Result.success("创建成功", need));
    }

    /**
     * 更新需求
     * PUT /api/need
     * @param request 更新请求
     * @param userId 当前用户ID
     * @return 更新后的需求
     */
    @PutMapping
    public ResponseEntity<Result<NeedDTO>> updateNeed(
            @Valid @RequestBody NeedUpdateRequest request,
            @AuthenticationPrincipal Long userId) {
        log.info("更新需求: userId={}, needId={}", userId, request.getId());
        NeedDTO need = needService.updateNeed(request, userId);
        return ResponseEntity.ok(Result.success("更新成功", need));
    }

    /**
     * 删除需求
     * DELETE /api/need/{id}
     * @param id 需求ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteNeed(
            @PathVariable Integer id,
            @AuthenticationPrincipal Long userId) {
        log.info("删除需求: userId={}, needId={}", userId, id);
        needService.deleteNeed(id, userId);
        return ResponseEntity.ok(Result.success("删除成功"));
    }

    /**
     * 更新需求状态
     * PUT /api/need/{id}/status
     * @param id 需求ID
     * @param status 新状态
     * @param userId 当前用户ID
     * @return 更新后的需求
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Result<NeedDTO>> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status,
            @AuthenticationPrincipal Long userId) {
        log.info("更新需求状态: userId={}, needId={}, status={}", userId, id, status);
        NeedDTO need = needService.updateStatus(id, status, userId);
        return ResponseEntity.ok(Result.success("状态更新成功", need));
    }
}
