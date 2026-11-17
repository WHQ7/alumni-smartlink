package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.CommentCreateRequest;
import com.alumni.dto.CommunityCommentDTO;
import com.alumni.dto.CommunityPostCreateRequest;
import com.alumni.dto.CommunityPostDTO;
import com.alumni.dto.CommunityPostUpdateRequest;
import com.alumni.service.CommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 社区帖子控制器（移动端兼容）
 * 路径：/api/post/*
 * 用于兼容移动端前端的 API 调用
 */
@RestController
@RequestMapping("/post")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final CommunityService communityService;

    /**
     * 获取所有帖子
     * GET /api/post/all
     */
    @GetMapping("/all")
    public ResponseEntity<Result<Map<String, Object>>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Long userId) {
        log.info("获取所有社区帖子: page={}, size={}, userId={}", page, size, userId);
        Map<String, Object> result = communityService.getPostList(page, size, userId);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取帖子详情
     * GET /api/post/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Result<CommunityPostDTO>> getPostById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        log.info("获取帖子详情: postId={}, userId={}", id, userId);
        CommunityPostDTO post = communityService.getPostById(id, userId);
        return ResponseEntity.ok(Result.success(post));
    }

    /**
     * 发布帖子
     * POST /api/post
     */
    @PostMapping
    public ResponseEntity<Result<CommunityPostDTO>> createPost(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal Long userId) {
        log.info("发布社区帖子: userId={}", userId);
        
        CommunityPostCreateRequest createRequest = new CommunityPostCreateRequest();
        createRequest.setContent((String) request.get("content"));
        if (request.get("images") != null) {
            @SuppressWarnings("unchecked")
            List<String> images = (List<String>) request.get("images");
            createRequest.setImages(images);
        }
        
        CommunityPostDTO post = communityService.createPost(createRequest, userId);
        return ResponseEntity.ok(Result.success("发布成功", post));
    }

    /**
     * 更新帖子
     * PUT /api/post/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Result<CommunityPostDTO>> updatePost(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal Long userId) {
        log.info("更新社区帖子: postId={}, userId={}", id, userId);
        
        CommunityPostUpdateRequest updateRequest = new CommunityPostUpdateRequest();
        updateRequest.setId(id);
        updateRequest.setContent((String) request.get("content"));
        if (request.get("images") != null) {
            @SuppressWarnings("unchecked")
            List<String> images = (List<String>) request.get("images");
            updateRequest.setImages(images);
        }
        
        CommunityPostDTO post = communityService.updatePost(updateRequest, userId);
        return ResponseEntity.ok(Result.success("更新成功", post));
    }

    /**
     * 删除帖子
     * DELETE /api/post/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        log.info("删除社区帖子: postId={}, userId={}", id, userId);
        communityService.deletePost(id, userId);
        return ResponseEntity.ok(Result.success("删除成功"));
    }

    /**
     * 获取当前用户的帖子
     * GET /api/post/user
     */
    @GetMapping("/user")
    public ResponseEntity<Result<Map<String, Object>>> getUserPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取用户社区帖子: userId={}, page={}, size={}", userId, page, size);
        Map<String, Object> result = communityService.getUserPosts(userId, page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 点赞帖子
     * POST /api/post/like/{id}
     */
    @PostMapping("/like/{id}")
    public ResponseEntity<Result<Map<String, Boolean>>> likePost(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        log.info("点赞帖子: postId={}, userId={}", id, userId);
        boolean liked = communityService.toggleLike(id, userId);
        Map<String, Boolean> result = Map.of("liked", true);
        return ResponseEntity.ok(Result.success("点赞成功", result));
    }

    /**
     * 取消点赞
     * POST /api/post/unlike/{id}
     */
    @PostMapping("/unlike/{id}")
    public ResponseEntity<Result<Map<String, Boolean>>> unlikePost(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        log.info("取消点赞: postId={}, userId={}", id, userId);
        boolean liked = communityService.toggleLike(id, userId);
        Map<String, Boolean> result = Map.of("liked", false);
        return ResponseEntity.ok(Result.success("取消点赞成功", result));
    }

    /**
     * 获取帖子评论
     * GET /api/post/{id}/comments
     */
    @GetMapping("/{id}/comments")
    public ResponseEntity<Result<Map<String, Object>>> getComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取帖子评论: postId={}, page={}, size={}", id, page, size);
        Map<String, Object> result = communityService.getComments(id, page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 添加评论
     * POST /api/post/{id}/comment
     */
    @PostMapping("/{id}/comment")
    public ResponseEntity<Result<CommunityCommentDTO>> addComment(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal Long userId) {
        log.info("添加评论: postId={}, userId={}", id, userId);
        
        CommentCreateRequest commentRequest = new CommentCreateRequest();
        commentRequest.setPostId(id);
        commentRequest.setContent(request.get("content"));
        
        CommunityCommentDTO comment = communityService.addComment(commentRequest, userId);
        return ResponseEntity.ok(Result.success("评论成功", comment));
    }
}
