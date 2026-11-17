package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.SupplyCreateRequest;
import com.alumni.dto.SupplyDTO;
import com.alumni.dto.SupplyUpdateRequest;
import com.alumni.service.SupplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 供给控制器
 * 处理供给的 CRUD 请求
 */
@RestController
@RequestMapping("/supply")
@RequiredArgsConstructor
@Slf4j
public class SupplyController {

    private final SupplyService supplyService;

    /**
     * 获取所有供给列表（支持分页）
     * GET /api/supply/all
     * @param page 页码（默认0）
     * @param size 每页大小（默认10）
     * @param category 分类（可选）
     * @param status 状态（可选）
     * @return 供给列表
     */
    @GetMapping("/all")
    public ResponseEntity<Result<Map<String, Object>>> getAllSupplies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        log.info("获取供给列表: page={}, size={}, category={}, status={}", page, size, category, status);
        Map<String, Object> result = supplyService.getSupplyList(page, size, category, status);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取可用供给列表
     * GET /api/supply/available
     * @param page 页码（默认0）
     * @param size 每页大小（默认10）
     * @return 可用供给列表
     */
    @GetMapping("/available")
    public ResponseEntity<Result<Map<String, Object>>> getAvailableSupplies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取可用供给列表: page={}, size={}", page, size);
        Map<String, Object> result = supplyService.getAvailableSupplyList(page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取当前用户的供给列表
     * GET /api/supply/user
     * @param userId 当前用户ID
     * @param page 页码（默认0）
     * @param size 每页大小（默认10）
     * @return 用户的供给列表
     */
    @GetMapping("/user")
    public ResponseEntity<Result<Map<String, Object>>> getUserSupplies(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取用户供给列表: userId={}, page={}, size={}", userId, page, size);
        Map<String, Object> result = supplyService.getUserSupplyList(userId, page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取供给详情
     * GET /api/supply/{id}
     * @param id 供给ID
     * @return 供给详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Result<SupplyDTO>> getSupplyById(@PathVariable Integer id) {
        log.info("获取供给详情: supplyId={}", id);
        SupplyDTO supply = supplyService.getSupplyById(id);
        return ResponseEntity.ok(Result.success(supply));
    }

    /**
     * 创建供给
     * POST /api/supply
     * @param request 创建请求
     * @param userId 当前用户ID
     * @return 创建的供给
     */
    @PostMapping
    public ResponseEntity<Result<SupplyDTO>> createSupply(
            @Valid @RequestBody SupplyCreateRequest request,
            @AuthenticationPrincipal Long userId) {
        log.info("创建供给: userId={}, title={}", userId, request.getTitle());
        SupplyDTO supply = supplyService.createSupply(request, userId);
        return ResponseEntity.ok(Result.success("创建成功", supply));
    }

    /**
     * 更新供给
     * PUT /api/supply
     * @param request 更新请求
     * @param userId 当前用户ID
     * @return 更新后的供给
     */
    @PutMapping
    public ResponseEntity<Result<SupplyDTO>> updateSupply(
            @Valid @RequestBody SupplyUpdateRequest request,
            @AuthenticationPrincipal Long userId) {
        log.info("更新供给: userId={}, supplyId={}", userId, request.getId());
        SupplyDTO supply = supplyService.updateSupply(request, userId);
        return ResponseEntity.ok(Result.success("更新成功", supply));
    }

    /**
     * 删除供给
     * DELETE /api/supply/{id}
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteSupply(
            @PathVariable Integer id,
            @AuthenticationPrincipal Long userId) {
        log.info("删除供给: userId={}, supplyId={}", userId, id);
        supplyService.deleteSupply(id, userId);
        return ResponseEntity.ok(Result.success("删除成功"));
    }

    /**
     * 更新供给状态
     * PUT /api/supply/{id}/status
     * @param id 供给ID
     * @param status 新状态
     * @param userId 当前用户ID
     * @return 更新后的供给
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Result<SupplyDTO>> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status,
            @AuthenticationPrincipal Long userId) {
        log.info("更新供给状态: userId={}, supplyId={}, status={}", userId, id, status);
        SupplyDTO supply = supplyService.updateStatus(id, status, userId);
        return ResponseEntity.ok(Result.success("状态更新成功", supply));
    }

    /**
     * 接单供给
     * POST /api/supply/match/{id}
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @PostMapping("/match/{id}")
    public ResponseEntity<Result<SupplyDTO>> matchSupply(
            @PathVariable Integer id,
            @AuthenticationPrincipal Long userId) {
        log.info("接单供给: userId={}, supplyId={}", userId, id);
        SupplyDTO supply = supplyService.matchSupply(id, userId);
        return ResponseEntity.ok(Result.success("接单成功", supply));
    }

    /**
     * 完成供给
     * POST /api/supply/complete/{id}
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @PostMapping("/complete/{id}")
    public ResponseEntity<Result<SupplyDTO>> completeSupply(
            @PathVariable Integer id,
            @AuthenticationPrincipal Long userId) {
        log.info("完成供给: userId={}, supplyId={}", userId, id);
        SupplyDTO supply = supplyService.completeSupply(id, userId);
        return ResponseEntity.ok(Result.success("已完成", supply));
    }

    /**
     * 取消供给
     * POST /api/supply/cancel/{id}
     * @param id 供给ID
     * @param userId 当前用户ID
     * @return 操作结果
     */
    @PostMapping("/cancel/{id}")
    public ResponseEntity<Result<SupplyDTO>> cancelSupply(
            @PathVariable Integer id,
            @AuthenticationPrincipal Long userId) {
        log.info("取消供给: userId={}, supplyId={}", userId, id);
        SupplyDTO supply = supplyService.cancelSupply(id, userId);
        return ResponseEntity.ok(Result.success("已取消", supply));
    }
}
