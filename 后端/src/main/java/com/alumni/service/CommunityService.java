package com.alumni.service;

import com.alumni.dto.*;
import com.alumni.entity.*;
import com.alumni.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 社区服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CommunityService {

    private final CommunityPostRepository postRepository;
    private final CommunityCommentRepository commentRepository;
    private final CommunityLikeRepository likeRepository;
    private final CommunityImageRepository imageRepository;
    private final UserRepository userRepository;

    /**
     * 创建社区帖子
     * @param request 创建请求
     * @param userId 当前用户ID
     * @return 帖子DTO
     */
    @Transactional
    public CommunityPostDTO createPost(CommunityPostCreateRequest request, Long userId) {
        CommunityPost post = CommunityPost.builder()
                .userId(userId)
                .content(request.getContent())
                .likeCount(0)
                .deleted(false)
                .build();

        post = postRepository.save(post);

        // 保存图片
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            for (String imageUrl : request.getImages()) {
                CommunityImage image = CommunityImage.builder()
                        .postId(post.getId())
                        .imageUrl(imageUrl)
                        .build();
                imageRepository.save(image);
            }
        }

        log.info("创建帖子成功: postId={}, userId={}", post.getId(), userId);

        return convertToDTO(post, userId);
    }

    /**
     * 更新社区帖子
     * @param request 更新请求
     * @param userId 当前用户ID
     * @return 帖子DTO
     */
    @Transactional
    public CommunityPostDTO updatePost(CommunityPostUpdateRequest request, Long userId) {
        CommunityPost post = postRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        // 验证是否为帖子所有者
        if (!post.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此帖子");
        }

        // 更新内容
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }

        post = postRepository.save(post);

        // 更新图片
        if (request.getImages() != null) {
            // 删除旧图片
            List<CommunityImage> oldImages = imageRepository.findByPostId(post.getId());
            imageRepository.deleteAll(oldImages);

            // 保存新图片
            for (String imageUrl : request.getImages()) {
                CommunityImage image = CommunityImage.builder()
                        .postId(post.getId())
                        .imageUrl(imageUrl)
                        .build();
                imageRepository.save(image);
            }
        }

        log.info("更新帖子成功: postId={}, userId={}", post.getId(), userId);

        return convertToDTO(post, userId);
    }

    /**
     * 删除社区帖子（软删除）
     * @param id 帖子ID
     * @param userId 当前用户ID
     */
    @Transactional
    public void deletePost(Long id, Long userId) {
        CommunityPost post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        // 验证是否为帖子所有者
        if (!post.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此帖子");
        }

        post.setDeleted(true);
        postRepository.save(post);

        log.info("删除帖子成功: postId={}, userId={}", id, userId);
    }

    /**
     * 获取社区帖子列表（分页）
     * @param page 页码
     * @param size 每页大小
     * @param userId 当前用户ID（可选，用于判断是否点赞）
     * @return 分页结果
     */
    public Map<String, Object> getPostList(int page, int size, Long userId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CommunityPost> postPage = postRepository.findAllByDeletedFalseOrderByCreatedAtDesc(pageable);

        List<CommunityPost> posts = postPage.getContent();
        if (posts.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("list", Collections.emptyList());
            result.put("total", 0L);
            result.put("page", page);
            result.put("size", size);
            return result;
        }

        List<Long> postIds = posts.stream().map(CommunityPost::getId).collect(Collectors.toList());
        Set<Long> userIds = posts.stream()
                .map(CommunityPost::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, User> userMap;
        if (!userIds.isEmpty()) {
            List<User> users = userRepository.findAllById(userIds);
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        } else {
            userMap = Collections.emptyMap();
        }

        List<Object[]> commentCounts = commentRepository.countByPostIds(postIds);
        final Map<Long, Integer> commentCountMap = commentCounts.stream()
                .collect(Collectors.toMap(
                    arr -> (Long) arr[0],
                    arr -> ((Number) arr[1]).intValue()
                ));

        final Set<Long> likedPostIds;
        if (userId != null) {
            List<Long> likedPostIdList = likeRepository.findPostIdsLikedByUser(postIds, userId);
            likedPostIds = new HashSet<>(likedPostIdList);
        } else {
            likedPostIds = Collections.emptySet();
        }

        List<CommunityImage> allImages = imageRepository.findByPostIds(postIds);
        final Map<Long, List<String>> imageMap = allImages.stream()
                .collect(Collectors.groupingBy(
                    CommunityImage::getPostId,
                    Collectors.mapping(CommunityImage::getImageUrl, Collectors.toList())
                ));

        List<CommunityPostDTO> postDTOs = posts.stream().map(post -> {
            CommunityPostDTO dto = new CommunityPostDTO();
            dto.setId(post.getId());
            dto.setUserId(post.getUserId());
            dto.setContent(post.getContent());
            dto.setLikeCount(post.getLikeCount());
            dto.setCreatedAt(post.getCreatedAt());
            dto.setUpdatedAt(post.getUpdatedAt());

            User user = userMap.get(post.getUserId());
            if (user != null) {
                dto.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
                dto.setUserAvatar(user.getAvatar());
                dto.setUserStatus(user.getStatus() != null ? user.getStatus().name() : null);
                dto.setUserVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            }

            dto.setCommentCount(commentCountMap.getOrDefault(post.getId(), 0));

            dto.setLiked(likedPostIds.contains(post.getId()));

            dto.setImages(imageMap.getOrDefault(post.getId(), Collections.emptyList()));

            return dto;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", postDTOs);
        result.put("total", postPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 获取帖子详情
     * @param id 帖子ID
     * @param userId 当前用户ID（可选，用于判断是否点赞）
     * @return 帖子DTO
     */
    public CommunityPostDTO getPostById(Long id, Long userId) {
        CommunityPost post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        return convertToDTO(post, userId);
    }

    /**
     * 获取用户的社区帖子
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getUserPosts(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CommunityPost> postPage = postRepository.findByUserIdAndDeletedFalse(userId, pageable);

        List<CommunityPostDTO> posts = postPage.getContent().stream()
                .map(post -> convertToDTO(post, userId))
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", postPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 检查点赞状态
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    public boolean checkLikeStatus(Long postId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        return likeRepository.existsByPostIdAndUserId(postId, userId);
    }

    /**
     * 点赞/取消点赞
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 是否点赞
     */
    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        Optional<CommunityLike> existingLike = likeRepository.findByPostIdAndUserId(postId, userId);

        if (existingLike.isPresent()) {
            // 取消点赞
            likeRepository.delete(existingLike.get());
            post.setLikeCount(post.getLikeCount() - 1);
            postRepository.save(post);
            log.info("取消点赞: postId={}, userId={}", postId, userId);
            return false;
        } else {
            // 点赞
            CommunityLike like = CommunityLike.builder()
                    .postId(postId)
                    .userId(userId)
                    .build();
            likeRepository.save(like);
            post.setLikeCount(post.getLikeCount() + 1);
            postRepository.save(post);
            log.info("点赞成功: postId={}, userId={}", postId, userId);
            return true;
        }
    }

    /**
     * 添加评论
     * @param request 评论请求
     * @param userId 用户ID
     * @return 评论DTO
     */
    @Transactional
    public CommunityCommentDTO addComment(CommentCreateRequest request, Long userId) {
        CommunityPost post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        CommunityComment comment = CommunityComment.builder()
                .postId(request.getPostId())
                .userId(userId)
                .content(request.getContent())
                .build();

        comment = commentRepository.save(comment);

        log.info("添加评论成功: commentId={}, postId={}, userId={}", comment.getId(), request.getPostId(), userId);

        return convertCommentToDTO(comment);
    }

    /**
     * 删除评论
     * @param commentId 评论ID
     * @param userId 用户ID
     */
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        CommunityComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        // 验证是否为评论所有者
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }

        commentRepository.delete(comment);

        log.info("删除评论成功: commentId={}, userId={}", commentId, userId);
    }

    /**
     * 获取评论列表
     * @param postId 帖子ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getComments(Long postId, int page, int size) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (post.getDeleted()) {
            throw new RuntimeException("帖子已被删除");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CommunityComment> commentPage = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);

        List<CommunityCommentDTO> comments = commentPage.getContent().stream()
                .map(this::convertCommentToDTO)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("list", comments);
        result.put("total", commentPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    /**
     * 将 CommunityPost 实体转换为 CommunityPostDTO
     */
    private CommunityPostDTO convertToDTO(CommunityPost post, Long currentUserId) {
        CommunityPostDTO dto = new CommunityPostDTO();
        dto.setId(post.getId());
        dto.setUserId(post.getUserId());
        dto.setContent(post.getContent());
        dto.setLikeCount(post.getLikeCount());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        // 获取用户信息
        if (post.getUserId() != null) {
            userRepository.findById(post.getUserId()).ifPresent(user -> {
                dto.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
                dto.setUserAvatar(user.getAvatar());
                dto.setUserStatus(user.getStatus() != null ? user.getStatus().name() : null);
                dto.setUserVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            });
        }

        // 获取评论数
        dto.setCommentCount(commentRepository.findByPostIdOrderByCreatedAtDesc(post.getId()).size());

        // 判断是否点赞
        if (currentUserId != null) {
            dto.setLiked(likeRepository.existsByPostIdAndUserId(post.getId(), currentUserId));
        } else {
            dto.setLiked(false);
        }

        // 获取图片列表
        List<CommunityImage> images = imageRepository.findByPostId(post.getId());
        dto.setImages(images.stream()
                .map(CommunityImage::getImageUrl)
                .collect(Collectors.toList()));

        return dto;
    }

    /**
     * 将 CommunityComment 实体转换为 CommunityCommentDTO
     */
    private CommunityCommentDTO convertCommentToDTO(CommunityComment comment) {
        CommunityCommentDTO dto = new CommunityCommentDTO();
        dto.setId(comment.getId());
        dto.setPostId(comment.getPostId());
        dto.setUserId(comment.getUserId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());

        // 获取用户信息
        if (comment.getUserId() != null) {
            userRepository.findById(comment.getUserId()).ifPresent(user -> {
                dto.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
                dto.setUserAvatar(user.getAvatar());
                dto.setUserStatus(user.getStatus() != null ? user.getStatus().name() : null);
                dto.setUserVerified(user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
            });
        }

        return dto;
    }
}
