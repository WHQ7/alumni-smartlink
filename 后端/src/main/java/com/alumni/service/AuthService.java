package com.alumni.service;

import com.alumni.dto.AuthResponse;
import com.alumni.dto.LoginRequest;
import com.alumni.dto.RegisterRequest;
import com.alumni.dto.UserDTO;
import com.alumni.entity.Major;
import com.alumni.entity.University;
import com.alumni.entity.User;
import com.alumni.entity.enums.UserStatus;
import com.alumni.repository.MajorRepository;
import com.alumni.repository.UniversityRepository;
import com.alumni.repository.UserRepository;
import com.alumni.repository.NeedRepository;
import com.alumni.repository.SupplyRepository;
import com.alumni.repository.CommunityPostRepository;
import com.alumni.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UniversityRepository universityRepository;
    private final MajorRepository majorRepository;
    private final NeedRepository needRepository;
    private final SupplyRepository supplyRepository;
    private final CommunityPostRepository communityPostRepository;

    /**
     * 用户注册
     * @param request 注册请求
     * @return 认证响应（包含 Token 和用户信息）
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }

        if (request.getUniversityId() != null) {
            University university = universityRepository.findById(request.getUniversityId())
                    .orElseThrow(() -> new RuntimeException("学校不存在"));
        }

        if (request.getMajorId() != null) {
            Major major = majorRepository.findById(request.getMajorId())
                    .orElseThrow(() -> new RuntimeException("专业不存在"));
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname() != null ? request.getNickname() : request.getUsername())
                .email(request.getEmail())
                .studentId(request.getStudentId())
                .graduationYear(request.getGraduationYear())
                .college(request.getCollege())
                .major(request.getMajor())
                .universityId(request.getUniversityId())
                .majorId(request.getMajorId())
                .role("user")
                .status(UserStatus.active)
                .build();

        user = userRepository.save(user);
        log.info("用户注册成功: userId={}, username={}", user.getId(), user.getUsername());

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        AuthResponse response = new AuthResponse(token, convertToDTO(user));
        return response;
    }

    /**
     * 用户登录
     * @param request 登录请求
     * @return 认证响应（包含 Token 和用户信息）
     */
    public AuthResponse login(LoginRequest request) {
        // 查找用户
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        // 检查用户状态
        if (user.getStatus() == UserStatus.disabled) {
            throw new RuntimeException("账号已被禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 生成 Token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        return new AuthResponse(token, convertToDTO(user));
    }

    /**
     * 获取当前用户信息
     * @param userId 用户ID
     * @return 用户信息 DTO
     */
    public UserDTO getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToDTO(user);
    }

    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 用户信息 DTO
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToDTO(user);
    }

    /**
     * 更新用户资料
     * @param userId 用户ID
     * @param userDTO 用户信息 DTO
     * @return 更新后的用户信息 DTO
     */
    @Transactional
    public UserDTO updateProfile(Long userId, UserDTO userDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (userDTO.getNickname() != null) {
            user.setNickname(userDTO.getNickname());
        }
        if (userDTO.getEmail() != null) {
            userRepository.findByEmail(userDTO.getEmail())
                    .filter(u -> !u.getId().equals(userId))
                    .ifPresent(u -> {
                        throw new RuntimeException("邮箱已被其他用户使用");
                    });
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getCompany() != null) {
            user.setCompany(userDTO.getCompany());
        }
        if (userDTO.getPosition() != null) {
            user.setPosition(userDTO.getPosition());
        }
        if (userDTO.getBio() != null) {
            user.setBio(userDTO.getBio());
        }
        if (userDTO.getSkills() != null) {
            user.setSkillList(userDTO.getSkills());
        }
        if (userDTO.getLocation() != null) {
            user.setLocation(userDTO.getLocation());
        }
        if (userDTO.getAvatar() != null) {
            user.setAvatar(userDTO.getAvatar());
        }

        user = userRepository.save(user);
        log.info("用户资料更新成功: userId={}", userId);

        return convertToDTO(user);
    }

    /**
     * 将 User 实体转换为 UserDTO
     * @param user 用户实体
     * @return 用户 DTO
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setStudentId(user.getStudentId());
        dto.setCollege(user.getCollege());
        dto.setMajor(user.getMajor());
        dto.setUniversityId(user.getUniversityId());
        dto.setMajorId(user.getMajorId());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setCompany(user.getCompany());
        dto.setPosition(user.getPosition());
        dto.setBio(user.getBio());
        dto.setSkills(user.getSkillList());
        dto.setLocation(user.getLocation());
        dto.setStatus(user.getStatus() != null ? user.getStatus().name() : UserStatus.active.name());
        dto.setIsAdmin(user.getIsAdmin());
        dto.setIsVerified(user.getStatus() == UserStatus.verified);

        if (user.getUniversityId() != null) {
            universityRepository.findById(user.getUniversityId())
                    .ifPresent(u -> dto.setUniversityName(u.getName()));
        }
        if (user.getMajorId() != null) {
            majorRepository.findById(user.getMajorId())
                    .ifPresent(m -> dto.setMajorName(m.getName()));
        }

        // 计算统计数据
        try {
            Long userId = user.getId();
            Integer userIdInt = userId.intValue();
            
            // 帖子数量 = 需求数量 + 供给数量
            long needCount = needRepository.countByUserIdAndDeleted(userIdInt, 0);
            long supplyCount = supplyRepository.countByUserIdAndDeleted(userIdInt, 0);
            dto.setPostCount((int)(needCount + supplyCount));
            
            // 动态数量
            long dynamicCount = communityPostRepository.findByUserIdAndDeletedFalse(userId, 
                    org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
            dto.setDynamicCount((int)dynamicCount);
            
            // 点赞数和评论数（暂时设为0，后续可以添加统计逻辑）
            dto.setLikeCount(0);
            dto.setCommentCount(0);
        } catch (Exception e) {
            log.warn("计算用户统计数据失败: userId={}, error={}", user.getId(), e.getMessage());
            // 设置默认值
            dto.setPostCount(0);
            dto.setDynamicCount(0);
            dto.setLikeCount(0);
            dto.setCommentCount(0);
        }

        return dto;
    }
}
