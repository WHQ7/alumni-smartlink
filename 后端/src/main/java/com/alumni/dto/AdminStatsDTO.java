package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 后台统计数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsDTO {

    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 总帖子数
     */
    private Long totalPosts;

    /**
     * 需求数量
     */
    private Long totalNeeds;

    /**
     * 供给数量
     */
    private Long totalSupplies;

    /**
     * 总匹配数
     */
    private Long totalMatches;

    /**
     * 总交易数
     */
    private Long totalTransactions;

    /**
     * 待审核帖子数
     */
    private Long pendingPosts;

    /**
     * 已完成交易数
     */
    private Long completedTransactions;

    /**
     * 成功匹配数
     */
    private Long successfulMatches;

    /**
     * 待审核认证数
     */
    private Long pendingVerifications;

    /**
     * 社区帖子数
     */
    private Long totalCommunityPosts;

    /**
     * 统计时间戳
     */
    private Long timestamp;

    /**
     * 用户增长趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserGrowthTrend {
        /**
         * 日期列表
         */
        private List<String> dates;

        /**
         * 每日新增用户数
         */
        private List<Long> dailyNew;

        /**
         * 累计用户数
         */
        private Long totalUsers;
    }

    /**
     * 帖子分类统计数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PostCategoryStats {
        /**
         * 类型统计（demand/supply）
         */
        private Map<String, Long> typeStats;

        /**
         * 状态统计（pending/published/closed）
         */
        private Map<String, Long> statusStats;

        /**
         * 总帖子数
         */
        private Long totalPosts;
    }

    /**
     * 匹配趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchTrend {
        /**
         * 日期列表
         */
        private List<String> dates;

        /**
         * 已完成匹配数
         */
        private List<Long> completed;

        /**
         * 待处理匹配数
         */
        private List<Long> pending;
    }
}
