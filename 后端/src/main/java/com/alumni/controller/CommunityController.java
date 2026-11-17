package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.*;
import com.alumni.service.CommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
@Slf4j
public class CommunityController {

    private final CommunityService communityService;

    @GetMapping("/posts")
    public ResponseEntity<Result<Map<String, Object>>> getPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取社区帖子列表: userId={}, page={}, size={}", userId, page, size);
        Map<String, Object> posts = communityService.getPostList(page, size, userId);
        return ResponseEntity.ok(Result.success(posts));
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<Result<CommunityPostDTO>> getPost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("获取帖子详情: postId={}, userId={}", id, userId);
        CommunityPostDTO post = communityService.getPostById(id, userId);
        return ResponseEntity.ok(Result.success(post));
    }

    @PostMapping("/posts")
    public ResponseEntity<Result<CommunityPostDTO>> createPost(
            @AuthenticationPrincipal Long userId,
            @RequestBody CommunityPostCreateRequest request) {
        log.info("创建帖子: userId={}", userId);
        CommunityPostDTO post = communityService.createPost(request, userId);
        return ResponseEntity.ok(Result.success(post));
    }

    @PutMapping("/posts/{id}")
    public ResponseEntity<Result<CommunityPostDTO>> updatePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody CommunityPostUpdateRequest request) {
        log.info("更新帖子: postId={}, userId={}", id, userId);
        request.setId(id);
        CommunityPostDTO post = communityService.updatePost(request, userId);
        return ResponseEntity.ok(Result.success(post));
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Result<Void>> deletePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("删除帖子: postId={}, userId={}", id, userId);
        communityService.deletePost(id, userId);
        return ResponseEntity.ok(Result.success(null));
    }

    @GetMapping("/posts/my")
    public ResponseEntity<Result<Map<String, Object>>> getMyPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取我的帖子: userId={}", userId);
        Map<String, Object> posts = communityService.getUserPosts(userId, page, size);
        return ResponseEntity.ok(Result.success(posts));
    }

    @GetMapping("/posts/user/{userId}")
    public ResponseEntity<Result<Map<String, Object>>> getUserPosts(
            @AuthenticationPrincipal Long currentUserId,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取用户帖子: targetUserId={}, currentUserId={}", userId, currentUserId);
        Map<String, Object> posts = communityService.getUserPosts(userId, page, size);
        return ResponseEntity.ok(Result.success(posts));
    }

    @PostMapping("/posts/{id}/like")
    public ResponseEntity<Result<Map<String, Object>>> toggleLike(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("切换点赞状态: postId={}, userId={}", id, userId);
        boolean liked = communityService.toggleLike(id, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/posts/{id}/like")
    public ResponseEntity<Result<Boolean>> checkLike(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("检查点赞状态: postId={}, userId={}", id, userId);
        boolean liked = communityService.checkLikeStatus(id, userId);
        return ResponseEntity.ok(Result.success(liked));
    }

    @GetMapping("/posts/{id}/comments")
    public ResponseEntity<Result<Map<String, Object>>> getComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("获取评论: postId={}", id);
        Map<String, Object> comments = communityService.getComments(id, page, size);
        return ResponseEntity.ok(Result.success(comments));
    }

    @PostMapping("/posts/{id}/comments")
    public ResponseEntity<Result<CommunityCommentDTO>> addComment(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        log.info("添加评论: postId={}, userId={}", id, userId);
        CommentCreateRequest commentRequest = new CommentCreateRequest();
        commentRequest.setPostId(id);
        commentRequest.setContent(request.get("content"));
        CommunityCommentDTO comment = communityService.addComment(commentRequest, userId);
        return ResponseEntity.ok(Result.success(comment));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Result<Void>> deleteComment(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        log.info("删除评论: commentId={}, userId={}", id, userId);
        communityService.deleteComment(id, userId);
        return ResponseEntity.ok(Result.success(null));
    }
}
