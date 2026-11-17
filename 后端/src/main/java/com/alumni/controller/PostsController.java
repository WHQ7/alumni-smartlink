package com.alumni.controller;

import com.alumni.common.Result;
import com.alumni.dto.*;
import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.User;
import com.alumni.entity.enums.PostStatus;
import com.alumni.repository.CategoryRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.UserRepository;
import com.alumni.service.DeepSeekService;
import com.alumni.service.MatchService;
import com.alumni.service.NeedService;
import com.alumni.service.SupplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子控制器（统一需求/供给）
 * 用于网页端前端
 */
@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
@Slf4j
public class PostsController {

    private final NeedRepository needRepository;
    private final SupplyRepository supplyRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final NeedService needService;
    private final SupplyService supplyService;
    private final DeepSeekService deepSeekService;

    /**
     * 获取帖子列表
     * GET /api/posts
     * @param type 类型：demand（需求）或 supply（供给）
     * @param category 分类
     * @param college 学院筛选
     * @param location 地区筛选
     * @param year 毕业年份筛选
     * @param keyword 关键词搜索
     * @param sort 排序方式：newest/oldest
     * @param page 页码
     * @param size 每页大小
     */
    @GetMapping
    public ResponseEntity<Result<Map<String, Object>>> getPosts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("获取帖子列表: type={}, category={}, college={}, location={}, year={}, keyword={}, sort={}, page={}, size={}", 
                type, category, college, location, year, keyword, sort, page, size);
        
        Sort.Direction sortDirection = "oldest".equalsIgnoreCase(sort) ? 
                Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, "createdAt"));
        
        List<Map<String, Object>> posts = new ArrayList<>();
        long total = 0;

        if (type == null || "demand".equalsIgnoreCase(type)) {
            Page<Need> needPage = needRepository.searchNeeds(
                    category, college, location, year, keyword, 
                    PostStatus.published, 0, pageable);
            posts.addAll(needPage.getContent().stream()
                    .map(this::convertNeedToMap)
                    .collect(Collectors.toList()));
            total += needPage.getTotalElements();
        }

        if (type == null || "supply".equalsIgnoreCase(type)) {
            Page<Supply> supplyPage = supplyRepository.searchSupplies(
                    category, college, location, year, keyword, 
                    PostStatus.published, 0, pageable);
            posts.addAll(supplyPage.getContent().stream()
                    .map(this::convertSupplyToMap)
                    .collect(Collectors.toList()));
            total += supplyPage.getTotalElements();
        }

        if (type == null) {
            posts.sort((a, b) -> {
                Object dateA = a.get("createdAt");
                Object dateB = b.get("createdAt");
                if (dateA == null && dateB == null) return 0;
                if (dateA == null) return 1;
                if (dateB == null) return -1;
                if (dateA instanceof LocalDateTime && dateB instanceof LocalDateTime) {
                    int cmp = ((LocalDateTime) dateB).compareTo((LocalDateTime) dateA);
                    return "oldest".equalsIgnoreCase(sort) ? -cmp : cmp;
                }
                return 0;
            });
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取我的帖子
     * GET /api/posts/my
     * @param type 类型：demand（需求）或 supply（供给），不传则返回全部
     */
    @GetMapping("/my")
    public ResponseEntity<Result<Map<String, Object>>> getMyPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("获取我的帖子: userId={}, type={}", userId, type);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        List<Map<String, Object>> posts = new ArrayList<>();
        long needTotal = 0;
        long supplyTotal = 0;
        
        if (type == null || "demand".equalsIgnoreCase(type)) {
            Page<Need> needPage = needRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);
            posts.addAll(needPage.getContent().stream()
                    .map(this::convertNeedToMap)
                    .collect(Collectors.toList()));
            needTotal = needPage.getTotalElements();
        }
        
        if (type == null || "supply".equalsIgnoreCase(type)) {
            Page<Supply> supplyPage = supplyRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);
            posts.addAll(supplyPage.getContent().stream()
                    .map(this::convertSupplyToMap)
                    .collect(Collectors.toList()));
            supplyTotal = supplyPage.getTotalElements();
        }

        if (type == null) {
            posts.sort((a, b) -> {
                Object dateA = a.get("createdAt");
                Object dateB = b.get("createdAt");
                if (dateA == null && dateB == null) return 0;
                if (dateA == null) return 1;
                if (dateB == null) return -1;
                if (dateA instanceof LocalDateTime && dateB instanceof LocalDateTime) {
                    return ((LocalDateTime) dateB).compareTo((LocalDateTime) dateA);
                }
                return 0;
            });
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", needTotal + supplyTotal);
        result.put("page", page);
        result.put("size", size);

        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取指定用户的帖子
     * GET /api/posts/user/{userId}
     * @param userId 用户ID
     * @param type 类型：demand（需求）或 supply（供给），不传则返回全部
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Result<Map<String, Object>>> getUserPosts(
            @PathVariable Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("获取用户帖子: userId={}, type={}", userId, type);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        List<Map<String, Object>> posts = new ArrayList<>();
        long needTotal = 0;
        long supplyTotal = 0;
        
        if (type == null || "demand".equalsIgnoreCase(type)) {
            Page<Need> needPage = needRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);
            posts.addAll(needPage.getContent().stream()
                    .map(this::convertNeedToMap)
                    .collect(Collectors.toList()));
            needTotal = needPage.getTotalElements();
        }
        
        if (type == null || "supply".equalsIgnoreCase(type)) {
            Page<Supply> supplyPage = supplyRepository.findByUserIdAndDeleted(userId.intValue(), 0, pageable);
            posts.addAll(supplyPage.getContent().stream()
                    .map(this::convertSupplyToMap)
                    .collect(Collectors.toList()));
            supplyTotal = supplyPage.getTotalElements();
        }

        if (type == null) {
            posts.sort((a, b) -> {
                Object dateA = a.get("createdAt");
                Object dateB = b.get("createdAt");
                if (dateA == null && dateB == null) return 0;
                if (dateA == null) return 1;
                if (dateB == null) return -1;
                if (dateA instanceof LocalDateTime && dateB instanceof LocalDateTime) {
                    return ((LocalDateTime) dateB).compareTo((LocalDateTime) dateA);
                }
                return 0;
            });
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", posts);
        result.put("total", needTotal + supplyTotal);
        result.put("page", page);
        result.put("size", size);

        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 获取帖子详情
     * GET /api/posts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Result<Map<String, Object>>> getPostById(
            @PathVariable Integer id,
            @RequestParam(required = false) String type) {
        
        log.info("获取帖子详情: id={}, type={}", id, type);
        
        // 先尝试查找需求
        Optional<Need> needOpt = needRepository.findByIdAndDeleted(id, 0);
        if (needOpt.isPresent() && (type == null || "demand".equalsIgnoreCase(type))) {
            return ResponseEntity.ok(Result.success(convertNeedToMap(needOpt.get())));
        }
        
        // 再尝试查找供给
        Optional<Supply> supplyOpt = supplyRepository.findByIdAndDeleted(id, 0);
        if (supplyOpt.isPresent() && (type == null || "supply".equalsIgnoreCase(type))) {
            return ResponseEntity.ok(Result.success(convertSupplyToMap(supplyOpt.get())));
        }
        
        return ResponseEntity.status(404)
                .body(Result.notFound("帖子不存在"));
    }

    /**
     * 获取所有学院列表
     * GET /api/posts/colleges
     */
    @GetMapping("/colleges")
    public ResponseEntity<Result<List<String>>> getColleges() {
        log.info("获取学院列表");
        // 返回预定义的学院列表
        List<String> colleges = Arrays.asList(
                "计算机学院", "软件学院", "信息学院", "商学院",
                "艺术学院", "外国语学院", "理学院", "工学院",
                "法学院", "医学院", "教育学院", "新闻传播学院"
        );
        return ResponseEntity.ok(Result.success(colleges));
    }

    /**
     * 获取所有地点列表
     * GET /api/posts/locations
     */
    @GetMapping("/locations")
    public ResponseEntity<Result<List<String>>> getLocations() {
        log.info("获取地点列表");
        // 返回预定义的地点列表
        List<String> locations = Arrays.asList(
                "北京", "上海", "广州", "深圳", "杭州",
                "南京", "成都", "武汉", "西安", "重庆"
        );
        return ResponseEntity.ok(Result.success(locations));
    }

    /**
     * 建议标签
     * POST /api/posts/suggest-tags
     */
    @PostMapping("/suggest-tags")
    public ResponseEntity<Result<Map<String, Object>>> suggestTags(
            @RequestBody Map<String, String> request) {
        
        log.info("建议标签: title={}", request.get("title"));
        
        String title = request.get("title");
        String content = request.get("content");
        String category = request.get("category");
        
        List<String> suggestedTags;
        try {
            String tagsStr = deepSeekService.generateTags(title, category, content);
            suggestedTags = Arrays.stream(tagsStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .limit(5)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("AI生成标签失败，使用简单逻辑: {}", e.getMessage());
            suggestedTags = new ArrayList<>();
            if (title != null) {
                String[] words = title.split("[\\s,，。、！？]+");
                for (String word : words) {
                    if (word.length() >= 2 && word.length() <= 6) {
                        suggestedTags.add(word);
                    }
                }
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("tags", suggestedTags.stream().distinct().limit(5).collect(Collectors.toList()));
        
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 创建帖子
     * POST /api/posts
     */
    @PostMapping
    public ResponseEntity<Result<Map<String, Object>>> createPost(
            @AuthenticationPrincipal Long userId,
            @RequestBody Map<String, Object> request) {
        
        String type = (String) request.get("type");
        String title = (String) request.get("title");
        String content = (String) request.get("content");
        if (content == null) {
            content = (String) request.get("description");
        }
        String category = (String) request.get("category");
        
        log.info("创建帖子: userId={}, type={}, title={}", userId, type, title);
        
        Map<String, Object> result;
        
        if ("supply".equalsIgnoreCase(type)) {
            SupplyCreateRequest supplyRequest = new SupplyCreateRequest();
            supplyRequest.setTitle(title);
            supplyRequest.setContent(content);
            supplyRequest.setCategory(category);
            if (request.get("tags") != null) {
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) request.get("tags");
                supplyRequest.setTags(String.join(",", tags));
            }
            if (request.get("location") != null) {
                supplyRequest.setLocation((String) request.get("location"));
            }
            
            SupplyDTO supply = supplyService.createSupply(supplyRequest, userId);
            result = convertSupplyDTOToMap(supply);
        } else {
            NeedCreateRequest needRequest = new NeedCreateRequest();
            needRequest.setTitle(title);
            needRequest.setContent(content);
            needRequest.setCategory(category);
            if (request.get("tags") != null) {
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) request.get("tags");
                needRequest.setTags(tags);
            }
            if (request.get("location") != null) {
                needRequest.setLocation((String) request.get("location"));
            }
            if (request.get("budget") != null) {
                needRequest.setBudget(new java.math.BigDecimal(request.get("budget").toString()));
            }
            
            NeedDTO need = needService.createNeed(needRequest, userId);
            result = convertNeedDTOToMap(need);
        }
        
        return ResponseEntity.ok(Result.success("创建成功", result));
    }

    /**
     * 更新帖子
     * PUT /api/posts/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Result<Map<String, Object>>> updatePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request) {
        
        String type = (String) request.get("type");
        String title = (String) request.get("title");
        String content = (String) request.get("content");
        if (content == null) {
            content = (String) request.get("description");
        }
        
        log.info("更新帖子: userId={}, postId={}, type={}", userId, id, type);
        
        Map<String, Object> result;
        
        if ("supply".equalsIgnoreCase(type)) {
            SupplyUpdateRequest supplyRequest = new SupplyUpdateRequest();
            supplyRequest.setId(id);
            supplyRequest.setTitle(title);
            supplyRequest.setContent(content);
            if (request.get("category") != null) {
                supplyRequest.setCategory((String) request.get("category"));
            }
            if (request.get("tags") != null) {
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) request.get("tags");
                supplyRequest.setTags(String.join(",", tags));
            }
            
            SupplyDTO supply = supplyService.updateSupply(supplyRequest, userId);
            result = convertSupplyDTOToMap(supply);
        } else {
            NeedUpdateRequest needRequest = new NeedUpdateRequest();
            needRequest.setId(id);
            needRequest.setTitle(title);
            needRequest.setContent(content);
            if (request.get("category") != null) {
                needRequest.setCategory((String) request.get("category"));
            }
            if (request.get("tags") != null) {
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) request.get("tags");
                needRequest.setTags(tags);
            }
            if (request.get("location") != null) {
                needRequest.setLocation((String) request.get("location"));
            }
            if (request.get("budget") != null) {
                needRequest.setBudget(new java.math.BigDecimal(request.get("budget").toString()));
            }
            
            NeedDTO need = needService.updateNeed(needRequest, userId);
            result = convertNeedDTOToMap(need);
        }
        
        return ResponseEntity.ok(Result.success("更新成功", result));
    }

    /**
     * 删除帖子
     * DELETE /api/posts/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deletePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id,
            @RequestParam(required = false) String type) {
        
        log.info("删除帖子: userId={}, postId={}, type={}", userId, id, type);
        
        if ("supply".equalsIgnoreCase(type)) {
            supplyService.deleteSupply(id, userId);
        } else if ("demand".equalsIgnoreCase(type)) {
            needService.deleteNeed(id, userId);
        } else {
            Optional<Need> needOpt = needRepository.findByIdAndDeleted(id, 0);
            if (needOpt.isPresent()) {
                needService.deleteNeed(id, userId);
            } else {
                Optional<Supply> supplyOpt = supplyRepository.findByIdAndDeleted(id, 0);
                if (supplyOpt.isPresent()) {
                    supplyService.deleteSupply(id, userId);
                } else {
                    return ResponseEntity.status(404)
                            .body(Result.notFound("帖子不存在"));
                }
            }
        }
        
        return ResponseEntity.ok(Result.success("删除成功"));
    }

    /**
     * 生成标签
     * POST /api/posts/{id}/generate-tags
     */
    @PostMapping("/{id}/generate-tags")
    public ResponseEntity<Result<Map<String, Object>>> generateTags(
            @AuthenticationPrincipal Long userId,
            @PathVariable Integer id,
            @RequestParam(required = false) String type) {
        
        log.info("生成标签: userId={}, postId={}, type={}", userId, id, type);
        
        List<String> generatedTags;
        
        if ("supply".equalsIgnoreCase(type)) {
            Supply supply = supplyRepository.findByIdAndDeleted(id, 0)
                    .orElseThrow(() -> new RuntimeException("供给不存在"));
            String tagsStr = deepSeekService.generateTags(supply.getTitle(), supply.getCategory(), supply.getContent());
            generatedTags = Arrays.stream(tagsStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            
            supply.setTags(String.join(",", generatedTags));
            supplyRepository.save(supply);
        } else {
            Need need = needRepository.findByIdAndDeleted(id, 0)
                    .orElseThrow(() -> new RuntimeException("需求不存在"));
            String tagsStr = deepSeekService.generateTags(need.getTitle(), need.getCategory(), need.getContent());
            generatedTags = Arrays.stream(tagsStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            
            need.setTags(String.join(",", generatedTags));
            needRepository.save(need);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("tags", generatedTags);
        
        return ResponseEntity.ok(Result.success(result));
    }

    /**
     * 转换 NeedDTO 到 Map
     */
    private Map<String, Object> convertNeedDTOToMap(NeedDTO need) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", need.getId());
        map.put("type", "demand");
        map.put("title", need.getTitle());
        map.put("content", need.getContent());
        map.put("category", need.getCategory());
        map.put("tags", need.getTags());
        map.put("aiKeywords", need.getAiKeywords());
        map.put("userId", need.getUserId());
        map.put("status", need.getStatus());
        map.put("viewCount", need.getViewCount());
        map.put("createdAt", need.getCreatedAt());
        map.put("updatedAt", need.getUpdatedAt());
        map.put("location", need.getLocation());
        map.put("budget", need.getBudget());
        return map;
    }

    /**
     * 转换 SupplyDTO 到 Map
     */
    private Map<String, Object> convertSupplyDTOToMap(SupplyDTO supply) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", supply.getId());
        map.put("type", "supply");
        map.put("title", supply.getTitle());
        map.put("content", supply.getContent());
        map.put("category", supply.getCategory());
        map.put("tags", supply.getTags());
        map.put("aiKeywords", supply.getAiKeywords());
        map.put("userId", supply.getUserId());
        map.put("status", supply.getStatus());
        map.put("viewCount", supply.getViewCount());
        map.put("createdAt", supply.getCreatedAt());
        map.put("updatedAt", supply.getUpdatedAt());
        return map;
    }

    /**
     * 转换 Need 到 Map
     */
    private Map<String, Object> convertNeedToMap(Need need) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", need.getId());
        map.put("type", "demand");
        map.put("title", need.getTitle());
        map.put("content", need.getContent());
        map.put("description", need.getContent());
        map.put("category", need.getCategory());
        map.put("tags", need.getTagList());
        map.put("aiKeywords", need.getAiKeywordList());
        map.put("userId", need.getUserId());
        map.put("status", need.getStatus() != null ? need.getStatus().name() : null);
        map.put("viewCount", need.getViewCount());
        map.put("createdAt", need.getCreatedAt());
        map.put("updatedAt", need.getUpdatedAt());
        map.put("location", need.getLocation());
        map.put("budget", need.getBudget());
        map.put("requireApproval", true);
        
        if (need.getCategory() != null) {
            categoryRepository.findByName(need.getCategory()).ifPresent(category -> {
                map.put("categoryId", category.getId());
            });
        }
        
        if (need.getUserId() != null) {
            userRepository.findById(need.getUserId().longValue()).ifPresent(user -> {
                map.put("publisher", buildPublisherMap(user));
                map.put("contactInfo", user.getPhone());
            });
        }
        
        return map;
    }

    /**
     * 转换 Supply 到 Map
     */
    private Map<String, Object> convertSupplyToMap(Supply supply) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", supply.getId());
        map.put("type", "supply");
        map.put("title", supply.getTitle());
        map.put("content", supply.getContent());
        map.put("description", supply.getContent());
        map.put("category", supply.getCategory());
        map.put("tags", supply.getTagList());
        map.put("aiKeywords", supply.getAiKeywordList());
        map.put("userId", supply.getUserId());
        map.put("status", supply.getStatus() != null ? supply.getStatus().name() : null);
        map.put("viewCount", supply.getViewCount());
        map.put("createdAt", supply.getCreatedAt());
        map.put("updatedAt", supply.getUpdatedAt());
        map.put("location", supply.getLocation());
        map.put("price", supply.getPrice());
        map.put("requireApproval", true);
        
        if (supply.getCategory() != null) {
            categoryRepository.findByName(supply.getCategory()).ifPresent(category -> {
                map.put("categoryId", category.getId());
            });
        }
        
        if (supply.getUserId() != null) {
            userRepository.findById(supply.getUserId().longValue()).ifPresent(user -> {
                map.put("publisher", buildPublisherMap(user));
                map.put("contactInfo", user.getPhone());
            });
        }
        
        return map;
    }
    
    /**
     * 构建发布者信息 Map
     */
    private Map<String, Object> buildPublisherMap(User user) {
        Map<String, Object> publisher = new HashMap<>();
        publisher.put("id", user.getId());
        publisher.put("nickname", user.getNickname());
        publisher.put("avatar", user.getAvatar());
        publisher.put("graduationYear", user.getGraduationYear());
        publisher.put("college", user.getCollege());
        publisher.put("company", user.getCompany());
        publisher.put("position", user.getPosition());
        publisher.put("status", user.getStatus() != null ? user.getStatus().name() : null);
        publisher.put("isVerified", user.getStatus() == com.alumni.entity.enums.UserStatus.verified);
        return publisher;
    }
}
