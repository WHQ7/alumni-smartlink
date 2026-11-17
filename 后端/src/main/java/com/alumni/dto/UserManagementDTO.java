package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserManagementDTO {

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
     * 所在地
     */
    private String location;

    /**
     * 用户状态
     */
    private String status;

    /**
     * 用户角色
     */
    private String role;

    /**
     * 是否已认证
     */
    private Boolean verified;

    /**
     * 需求发布数
     */
    private Integer needCount;

    /**
     * 供给发布数
     */
    private Integer supplyCount;

    /**
     * 技能标签
     */
    private List<String> skills;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 用户状态更新请求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {
        /**
         * 新状态
         */
        private String status;
    }

    /**
     * 用户查询参数
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueryParams {
        /**
         * 关键词（用户名/昵称）
         */
        private String keyword;

        /**
         * 学院
         */
        private String college;

        /**
         * 毕业年份
         */
        private Integer graduationYear;

        /**
         * 用户状态
         */
        private String status;

        /**
         * 页码（从0开始）
         */
        private Integer page;

        /**
         * 每页大小
         */
        private Integer size;
    }
}
