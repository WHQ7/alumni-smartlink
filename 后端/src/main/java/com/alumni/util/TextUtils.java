package com.alumni.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.dictionary.CoreSynonymDictionary;

/**
 * 文本处理工具类
 */
public final class TextUtils {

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
            "元", "万", "亿", "千", "百", "十", "个");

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
            "国画", "绘画", "美术", "艺术", "乐器", "音乐", "钢琴", "吉他");

    private static final int DEFAULT_KEYWORD_COUNT = 10;
    private static final double SEMANTIC_THRESHOLD = 0.1;

    private static final Map<String, Set<String>> SYNONYM_GROUPS = new HashMap<>();

    static {
        SYNONYM_GROUPS.put("创业", Set.of("创业", "创业公司", "初创公司", "初创企业", "创业项目", "创业团队"));
        SYNONYM_GROUPS.put("招聘", Set.of("招聘", "求职", "招人", "招工", "招聘会", "人才招聘"));
        SYNONYM_GROUPS.put("投资", Set.of("投资", "融资", "天使投资", "风险投资", "投资人", "投资机构"));
        SYNONYM_GROUPS.put("开发", Set.of("开发", "编程", "程序员", "开发工程师", "软件开发", "代码"));
        SYNONYM_GROUPS.put("Java", Set.of("Java", "Java开发", "Java后端", "JVM", "Spring"));
        SYNONYM_GROUPS.put("Python", Set.of("Python", "Python开发", "Python后端", "数据分析", "机器学习"));
        SYNONYM_GROUPS.put("前端", Set.of("前端", "前端开发", "Web前端", "HTML", "CSS", "JavaScript", "Vue", "React"));
        SYNONYM_GROUPS.put("后端", Set.of("后端", "后端开发", "服务端", "服务器", "API", "接口"));
        SYNONYM_GROUPS.put("合伙人", Set.of("合伙人", "联合创始人", "合作伙伴", "合作", "共创"));
        SYNONYM_GROUPS.put("书法", Set.of("书法", "软笔书法", "硬笔书法", "毛笔字", "写字", "练字", "楷书", "行书", "草书", "隶书", "篆书"));
        SYNONYM_GROUPS.put("绘画", Set.of("绘画", "画画", "国画", "美术", "绘画艺术", "画画技巧"));
        SYNONYM_GROUPS.put("学习", Set.of("学习", "想学", "培训", "课程", "教学", "辅导"));
        SYNONYM_GROUPS.put("教学", Set.of("教学", "教授", "教导", "指导", "授课", "讲课"));
    }

    private TextUtils() {
    }

    public static Set<String> extractKeywords(String text) {
        if (text == null)
            return Collections.emptySet();

        return Arrays.stream(text.toLowerCase()
                .split("[\\s,，。.!！?？、；;：:\"\"''()（）【】\\[\\]]+"))
                .filter(word -> word.length() >= 2)
                .filter(word -> !STOP_WORDS.contains(word))
                .collect(Collectors.toSet());
    }

    public static List<String> extractKeywordsWithHanLP(String text) {
        return extractKeywordsWithHanLP(text, DEFAULT_KEYWORD_COUNT);
    }

    public static List<String> extractKeywordsWithHanLP(String text, int count) {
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

            List<String> highValueKeywords = filtered.stream()
                    .filter(word -> HIGH_VALUE_WORDS.contains(word))
                    .collect(Collectors.toList());

            List<String> otherKeywords = filtered.stream()
                    .filter(word -> !HIGH_VALUE_WORDS.contains(word))
                    .collect(Collectors.toList());

            List<String> result = new java.util.ArrayList<>();
            result.addAll(highValueKeywords);
            result.addAll(otherKeywords);

            if (result.size() > count) {
                result = result.subList(0, count);
            }

            return result;
        } catch (Exception e) {
            return extractKeywordsBasic(text, count);
        }
    }

    private static boolean isLowQualityKeyword(String word) {
        if (word == null || word.isEmpty()) {
            return true;
        }

        if (word.matches("^[0-9]+$")) {
            return true;
        }

        if (word.matches("^[a-zA-Z]$")) {
            return true;
        }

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

    private static List<String> extractKeywordsBasic(String text, int count) {
        Set<String> keywords = extractKeywords(text);
        return keywords.stream()
                .limit(count)
                .collect(Collectors.toList());
    }

    public static double calculateSemanticSimilarity(String text1, String text2) {
        List<String> keywords1 = extractKeywordsWithHanLP(text1, DEFAULT_KEYWORD_COUNT);
        List<String> keywords2 = extractKeywordsWithHanLP(text2, DEFAULT_KEYWORD_COUNT);

        if (keywords1.isEmpty() || keywords2.isEmpty())
            return 0.0;

        return calculateCrossSimilarity(keywords1, keywords2);
    }

    public static double calculateCrossSimilarity(List<String> keywords1, List<String> keywords2) {
        if (keywords1 == null || keywords1.isEmpty() || keywords2 == null || keywords2.isEmpty()) {
            return 0.0;
        }

        double totalScore = 0.0;
        for (String k1 : keywords1) {
            double maxSim = 0.0;
            for (String k2 : keywords2) {
                double sim = calculateWordSimilarity(k1, k2);
                if (sim > maxSim) {
                    maxSim = sim;
                }
            }
            totalScore += maxSim;
        }

        return totalScore / keywords1.size();
    }

    public static double calculateWordSimilarity(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0.0;
        }

        if (word1.equals(word2)) {
            return 1.0;
        }

        double synonymScore = checkSynonymGroups(word1, word2);
        if (synonymScore > 0) {
            return synonymScore;
        }

        if (word1.contains(word2) || word2.contains(word1)) {
            double lenRatio = (double) Math.min(word1.length(), word2.length())
                    / Math.max(word1.length(), word2.length());
            return 0.5 + lenRatio * 0.3;
        }

        try {
            double sim = CoreSynonymDictionary.similarity(word1, word2);
            if (sim >= SEMANTIC_THRESHOLD) {
                return sim;
            }
        } catch (Exception e) {
            // ignore
        }

        return 0.0;
    }

    private static double checkSynonymGroups(String word1, String word2) {
        for (Map.Entry<String, Set<String>> entry : SYNONYM_GROUPS.entrySet()) {
            Set<String> group = entry.getValue();
            boolean found1 = group.contains(word1);
            boolean found2 = group.contains(word2);

            if (found1 && found2) {
                if (word1.equals(word2)) {
                    return 1.0;
                }
                return 0.85;
            }

            for (String synonym : group) {
                if ((word1.contains(synonym) || synonym.contains(word1)) && found2) {
                    return 0.75;
                }
                if ((word2.contains(synonym) || synonym.contains(word2)) && found1) {
                    return 0.75;
                }
            }
        }
        return 0.0;
    }

    public static Map<String, Integer> calculateWordFrequency(String text) {
        Map<String, Integer> freqMap = new HashMap<>();
        Set<String> words = extractKeywords(text);
        for (String word : words) {
            freqMap.merge(word, 1, (a, b) -> a + b);
        }
        return freqMap;
    }

    public static Set<String> extractImportantKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        Set<String> words = extractKeywords(text);
        for (String word : words) {
            if (HIGH_VALUE_WORDS.contains(word)) {
                keywords.add(word);
            }
        }
        return keywords;
    }

    public static double calculateJaccardSimilarity(String text1, String text2) {
        Set<String> words1 = extractKeywords(text1);
        Set<String> words2 = extractKeywords(text2);

        if (words1.isEmpty() || words2.isEmpty())
            return 0.0;

        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);

        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);

        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    public static double calculateTitleMatchScore(String title1, String title2) {
        if (title1 == null || title2 == null || title1.isEmpty() || title2.isEmpty()) {
            return 0.0;
        }

        Set<String> words1 = extractKeywords(title1);
        Set<String> words2 = extractKeywords(title2);

        if (words1.isEmpty() || words2.isEmpty())
            return 0.0;

        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);

        return (double) intersection.size() / Math.sqrt(words1.size() * words2.size());
    }
}
