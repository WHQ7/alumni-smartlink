package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户信息传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 学号
     */
    private String studentId;

    /**
     * 学院
     */
    private String college;

    /**
     * 专业
     */
    private String major;

    /**
     * 学校ID
     */
    private Long universityId;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 学校名称
     */
    private String universityName;

    /**
     * 专业名称（来自专业表）
     */
    private String majorName;

    /**
     * 毕业年份
     */
    private Integer graduationYear;

    /**
     * 公司
     */
    private String company;

    /**
     * 职位
     */
    private String position;

    /**
     * 个人简介
     */
    private String bio;

    /**
     * 技能标签列表
     */
    private List<String> skills;

    /**
     * 所在地
     */
    private String location;

    /**
     * 用户状态
     */
    private String status;

    /**
     * 是否是管理员
     */
    private Boolean isAdmin;

    /**
     * 是否已认证
     */
    private Boolean isVerified;

    /**
     * 发布的帖子数量
     */
    private Integer postCount;

    /**
     * 发布的动态数量
     */
    private Integer dynamicCount;

    /**
     * 获得的点赞数
     */
    private Integer likeCount;

    /**
     * 获得的评论数
     */
    private Integer commentCount;

    /**
     * 简化构造函数（用于列表显示）
     */
    public UserDTO(Long id, String username, String nickname, String avatar, String college, Integer graduationYear, String company, String position) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.avatar = avatar;
        this.college = college;
        this.graduationYear = graduationYear;
        this.company = company;
        this.position = position;
    }
}
