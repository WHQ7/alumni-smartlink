package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.AuthResponse;
import com.alumni.dto.LoginRequest;
import com.alumni.dto.RegisterRequest;
import com.alumni.dto.UserDTO;
import com.alumni.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 * 处理用户注册、登录、获取用户信息等请求
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * 用户注册
     * POST /auth/register
     * @param request 注册请求
     * @return 认证响应（包含 Token 和用户信息）
     */
    @PostMapping("/register")
    public ResponseEntity<Result<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求: username={}", request.getUsername());
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(Result.success("注册成功", response));
    }

    /**
     * 用户登录
     * POST /auth/login
     * @param request 登录请求
     * @return 认证响应（包含 Token 和用户信息）
     */
    @PostMapping("/login")
    public ResponseEntity<Result<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求: username={}", request.getUsername());
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(Result.success("登录成功", response));
    }

    /**
     * 获取当前用户信息
     * GET /auth/me
     * @param userId 当前登录用户ID（从 SecurityContext 获取）
     * @return 用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<Result<UserDTO>> getCurrentUser(@AuthenticationPrincipal Long userId) {
        log.info("获取当前用户信息: userId={}", userId);
        UserDTO user = authService.getCurrentUser(userId);
        return ResponseEntity.ok(Result.success(user));
    }

    /**
     * 更新用户资料
     * PUT /auth/profile
     * @param userId 当前登录用户ID
     * @param userDTO 用户信息
     * @return 更新后的用户信息
     */
    @PutMapping("/profile")
    public ResponseEntity<Result<UserDTO>> updateProfile(
            @AuthenticationPrincipal Long userId,
            @RequestBody UserDTO userDTO) {
        log.info("更新用户资料: userId={}", userId);
        UserDTO updatedUser = authService.updateProfile(userId, userDTO);
        return ResponseEntity.ok(Result.success("资料更新成功", updatedUser));
    }

    /**
     * 根据ID获取用户信息
     * GET /auth/user/{id}
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<Result<UserDTO>> getUserById(@PathVariable Long id) {
        log.info("获取用户信息: userId={}", id);
        UserDTO user = authService.getUserById(id);
        return ResponseEntity.ok(Result.success(user));
    }
}
