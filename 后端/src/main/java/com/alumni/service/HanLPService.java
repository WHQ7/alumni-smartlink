package com.alumni.service;

import com.hankcs.hanlp.HanLP;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * HanLP 本地关键词提取服务
 * 当 DeepSeek API 调用失败时作为后备方案
 */
@Slf4j
@Service
public class HanLPService {

    @Value("${hanlp.enable:true}")
    private boolean hanlpEnabled;

    /**
     * 停用词集合
     */
    private static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "是", "在", "有", "和", "与", "或", "等",
            "我", "你", "他", "她", "它", "这", "那", "之", "为",
            "以", "于", "上", "下", "中", "来", "去", "到", "从",
            "向", "把", "被", "让", "给",
            "找", "希望", "做", "熟悉", "要求", "需要", "可以", "能够",
            "提供", "进行", "通过", "实现", "使用", "包括", "以及",
            "主要", "相关", "具有", "优先", "最好", "或者", "并且",
            "如果", "因为", "所以", "但是", "然后", "已经", "正在",
            "一位", "一些", "一个", "这个", "那个", "这些", "那些",
            "非常", "很", "比较", "更", "最", "太", "特别",
            "年", "月", "日", "时", "分", "秒", "周", "周末",
            "元", "万", "亿", "千", "百", "十", "个"
    );

    /**
     * 高价值关键词
     */
    private static final List<String> HIGH_VALUE_WORDS = List.of(
            "AI", "人工智能", "大模型", "GPT", "算法", "机器学习", "深度学习",
            "创业", "合伙人", "投资", "融资", "天使轮", "Pre-A", "A轮",
            "内推", "求职", "招聘", "岗位", "面试", "简历", "薪资",
            "开发", "编程", "Java", "Python", "前端", "后端", "全栈",
            "设计", "UI", "UX", "品牌", "营销", "运营", "推广",
            "电商", "跨境", "亚马逊", "独立站", "直播", "短视频",
            "供应链", "工厂", "仓储", "物流", "一件代发",
            "导师", "指导", "咨询", "顾问", "培训", "学习",
            "健身", "瑜伽", "篮球", "羽毛球", "跑步", "运动",
            "摄影", "摄像", "剪辑", "视频", "后期",
            "书法", "软笔", "硬笔", "毛笔", "楷书", "行书", "草书", "隶书", "篆书",
            "国画", "绘画", "美术", "艺术", "乐器", "音乐", "钢琴", "吉他"
    );

    /**
     * 提取关键词
     *
     * @param text  文本内容
     * @param count 提取数量
     * @return 关键词列表
     */
    public List<String> extractKeywords(String text, int count) {
        if (!hanlpEnabled) {
            log.warn("HanLP is disabled");
            return Collections.emptyList();
        }

        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            List<String> rawKeywords = HanLP.extractKeyword(text.trim(), count * 2);

            List<String> filtered = rawKeywords.stream()
                    .filter(word -> word.length() >= 2)
                    .filter(word -> !STOP_WORDS.contains(word))
                    .filter(word -> !isLowQualityKeyword(word))
                    .collect(Collectors.toList());

            // 优先高价值关键词
            List<String> highValueKeywords = filtered.stream()
                    .filter(HIGH_VALUE_WORDS::contains)
                    .collect(Collectors.toList());

            List<String> otherKeywords = filtered.stream()
                    .filter(word -> !HIGH_VALUE_WORDS.contains(word))
                    .collect(Collectors.toList());

            List<String> result = new ArrayList<>();
            result.addAll(highValueKeywords);
            result.addAll(otherKeywords);

            if (result.size() > count) {
                result = result.subList(0, count);
            }

            log.debug("HanLP extracted {} keywords from text", result.size());
            return result;
        } catch (Exception e) {
            log.error("HanLP keyword extraction failed", e);
            return extractKeywordsBasic(text, count);
        }
    }

    /**
     * 提取关键词（默认数量）
     */
    public List<String> extractKeywords(String text) {
        return extractKeywords(text, 10);
    }

    /**
     * 提取标签
     *
     * @param title       标题
     * @param description 描述
     * @return 标签字符串（逗号分隔）
     */
    public String extractTags(String title, String description) {
        String fullText = (title != null ? title : "") + " " + (description != null ? description : "");
        List<String> keywords = extractKeywords(fullText, 5);
        return String.join(",", keywords);
    }

    /**
     * 计算文本相似度
     *
     * @param text1 文本1
     * @param text2 文本2
     * @return 相似度分数 (0-100)
     */
    public int calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
            return 0;
        }

        List<String> keywords1 = extractKeywords(text1, 10);
        List<String> keywords2 = extractKeywords(text2, 10);

        if (keywords1.isEmpty() || keywords2.isEmpty()) {
            return 0;
        }

        Set<String> set1 = new HashSet<>(keywords1);
        Set<String> set2 = new HashSet<>(keywords2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0 : (int) ((double) intersection.size() / union.size() * 100);
    }

    /**
     * 判断是否为低质量关键词
     */
    private boolean isLowQualityKeyword(String word) {
        if (word == null || word.isEmpty()) {
            return true;
        }

        // 纯数字
        if (word.matches("^[0-9]+$")) {
            return true;
        }

        // 单个字母
        if (word.matches("^[a-zA-Z]$")) {
            return true;
        }

        // 低质量模式
        String[] lowQualityPatterns = {
                "经验", "基础", "能力", "水平", "方面", "问题", "情况",
                "时间", "地点", "方式", "方法", "过程", "结果",
                "工作", "事情", "东西", "内容", "信息", "资料"
        };

        for (String pattern : lowQualityPatterns) {
            if (word.equals(pattern)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 基础关键词提取（HanLP 失败时的后备方案）
     */
    private List<String> extractKeywordsBasic(String text, int count) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }

        return Arrays.stream(text.toLowerCase()
                .split("[\\s,，。.!！?？、；;：:\"\"''()（）【】\\[\\]]+"))
                .filter(word -> word.length() >= 2)
                .filter(word -> !STOP_WORDS.contains(word))
                .distinct()
                .limit(count)
                .collect(Collectors.toList());
    }
}
