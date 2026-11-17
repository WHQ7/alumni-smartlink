package com.alumni.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.alumni.entity.Need;
import com.alumni.entity.Supply;
import com.alumni.entity.User;
import com.hankcs.hanlp.dictionary.CoreSynonymDictionary;

import lombok.extern.slf4j.Slf4j;

/**
 * 分数计算器
 * 用于计算匹配各维度的分数
 */
@Slf4j
@Component
public class ScoreCalculator {

    // 缓存提取的标签，避免重复计算
    private final ConcurrentHashMap<String, List<String>> tagsCache = new ConcurrentHashMap<>();

    /**
     * 预提取所有帖子的标签（使用本地HanLP快速提取）
     */
    public void preExtractTagsForNeeds(List<Need> needs) {
        log.info("Pre-extracting tags for {} needs using local method", needs.size());
        for (Need need : needs) {
            if ((need.getTags() == null || need.getTags().isEmpty()) && need.getTitle() != null) {
                String cacheKey = need.getTitle() + "|" + (need.getContent() != null ? need.getContent() : "");
                if (!tagsCache.containsKey(cacheKey)) {
                    List<String> tags = extractTagsLocal(need.getTitle(), need.getContent());
                    tagsCache.put(cacheKey, tags);
                }
            }
        }
    }

    /**
     * 预提取所有供给的标签
     */
    public void preExtractTagsForSupplies(List<Supply> supplies) {
        log.info("Pre-extracting tags for {} supplies using local method", supplies.size());
        for (Supply supply : supplies) {
            if ((supply.getTags() == null || supply.getTags().isEmpty()) && supply.getTitle() != null) {
                String cacheKey = supply.getTitle() + "|" + (supply.getContent() != null ? supply.getContent() : "");
                if (!tagsCache.containsKey(cacheKey)) {
                    List<String> tags = extractTagsLocal(supply.getTitle(), supply.getContent());
                    tagsCache.put(cacheKey, tags);
                }
            }
        }
    }

    /**
     * 使用本地HanLP快速提取标签
     */
    private List<String> extractTagsLocal(String title, String content) {
        StringBuilder textBuilder = new StringBuilder();
        if (title != null && !title.isEmpty()) {
            textBuilder.append(title).append(" ");
        }
        if (content != null && !content.isEmpty()) {
            textBuilder.append(content);
        }
        String text = textBuilder.toString().trim();
        if (!text.isEmpty()) {
            return TextUtils.extractKeywordsWithHanLP(text, 5);
        }
        return new ArrayList<>();
    }

    /**
     * 计算类别相似度分数
     * @param category1 类别1
     * @param category2 类别2
     * @return 相似度分数 (0.1 - 1.0)
     */
    public double calculateCategorySimilarityScore(String category1, String category2) {
        double score = CategorySimilarityMatrix.getSimilarity(category1, category2);
        // 确保最低分数为 0.1 (10%)，避免出现 0% 匹配度
        return Math.max(score, 0.1);
    }

    /**
     * 计算标签相似度分数
     */
    public double calculateTagSimilarityScore(String tags1, String tags2, String title1, String content1, String title2, String content2) {
        List<String> list1 = extractTags(tags1, title1, content1);
        List<String> list2 = extractTags(tags2, title2, content2);

        if (list1.isEmpty() && list2.isEmpty()) {
            return 0.15;
        }

        if (list1.isEmpty() || list2.isEmpty()) {
            return 0.12;
        }

        Set<String> set1 = new HashSet<>(list1);
        Set<String> set2 = new HashSet<>(list2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        double exactMatchScore = set2.isEmpty() ? 0.0 : (double) intersection.size() / set2.size();

        double semanticMatchScore = 0.0;
        for (String tag1 : list1) {
            double maxSim = 0.0;
            for (String tag2 : list2) {
                if (!tag1.equals(tag2)) {
                    double sim = calculateTagSemanticSimilarity(tag1, tag2);
                    if (sim > maxSim) {
                        maxSim = sim;
                    }
                } else {
                    maxSim = 1.0;
                    break;
                }
            }
            semanticMatchScore += maxSim;
        }
        semanticMatchScore = semanticMatchScore / list1.size();

        double score = Math.max(exactMatchScore, semanticMatchScore * 0.85);

        // 检查领域相关性
        double domainRelevance = calculateDomainRelevance(list1, list2);
        score = score * domainRelevance;

        return Math.max(score, 0.1);
    }

    /**
     * 提取标签：优先使用显式标签，若为空则提取标签
     */
    private List<String> extractTags(String tags, String title, String content) {
        if (tags != null && !tags.isEmpty()) {
            List<String> tagList = java.util.Arrays.stream(tags.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(java.util.stream.Collectors.toList());
            if (!tagList.isEmpty()) {
                return tagList;
            }
        }

        String cacheKey = title + "|" + (content != null ? content : "");
        List<String> cachedTags = tagsCache.get(cacheKey);
        if (cachedTags != null) {
            return cachedTags;
        }

        List<String> extractedTags = extractTagsLocal(title, content);
        if (!extractedTags.isEmpty()) {
            tagsCache.put(cacheKey, extractedTags);
            return extractedTags;
        }

        return new ArrayList<>();
    }

    private double calculateTagSemanticSimilarity(String tag1, String tag2) {
        if (tag1.equalsIgnoreCase(tag2)) {
            return 1.0;
        }

        double synonymScore = TextUtils.calculateWordSimilarity(tag1, tag2);
        if (synonymScore > 0) {
            return synonymScore;
        }

        try {
            double sim = CoreSynonymDictionary.similarity(tag1, tag2);
            if (sim > 0.1) {
                return sim;
            }
        } catch (Exception e) {
            // ignore
        }

        if (tag1.contains(tag2) || tag2.contains(tag1)) {
            double lenRatio = (double) Math.min(tag1.length(), tag2.length()) / Math.max(tag1.length(), tag2.length());
            return 0.5 + lenRatio * 0.3;
        }

        return 0.0;
    }

    private double calculateDomainRelevance(List<String> tags1, List<String> tags2) {
        Set<String> techDomain = Set.of("Java", "Python", "前端", "后端", "开发", "编程", "Spring",
                "Vue", "React", "API", "微服务", "分布式", "数据库", "算法", "AI", "GPT", "机器学习");

        Set<String> artDomain = Set.of("书法", "绘画", "国画", "美术", "艺术", "音乐", "钢琴", "吉他",
                "楷书", "行书", "软笔", "硬笔", "毛笔");

        Set<String> sportsDomain = Set.of("健身", "瑜伽", "篮球", "羽毛球", "跑步", "运动", "游泳", "足球");

        Set<String> businessDomain = Set.of("创业", "投资", "融资", "合伙人", "营销", "运营", "电商");

        List<Set<String>> domains = List.of(techDomain, artDomain, sportsDomain, businessDomain);

        int domain1 = -1;
        int domain2 = -1;

        for (int i = 0; i < domains.size(); i++) {
            for (String tag : tags1) {
                if (domains.get(i).contains(tag)) {
                    domain1 = i;
                    break;
                }
            }
            for (String tag : tags2) {
                if (domains.get(i).contains(tag)) {
                    domain2 = i;
                    break;
                }
            }
            if (domain1 != -1 || domain2 != -1) {
                break;
            }
        }

        if (domain1 == -1 || domain2 == -1) {
            return 1.0;
        }

        if (domain1 == domain2) {
            return 1.0;
        }

        return 0.3;
    }

    /**
     * 计算需求与供给的关键词匹配分数
     */
    public double calculateKeywordScoreForNeedSupply(Need need, Supply supply) {
        List<String> needKeywords = extractEffectiveKeywordsForNeed(need);
        List<String> supplyKeywords = extractEffectiveKeywordsForSupply(supply);

        if (needKeywords.isEmpty() || supplyKeywords.isEmpty()) {
            return 0.1;
        }

        double semanticScore = TextUtils.calculateCrossSimilarity(needKeywords, supplyKeywords);

        double titleKeywordScore = 0.0;
        if (need.getTitle() != null && supply.getTitle() != null) {
            List<String> titleKeywords1 = TextUtils.extractKeywordsWithHanLP(need.getTitle(), 5);
            List<String> titleKeywords2 = TextUtils.extractKeywordsWithHanLP(supply.getTitle(), 5);
            titleKeywordScore = TextUtils.calculateCrossSimilarity(titleKeywords1, titleKeywords2);
        }

        double finalScore = semanticScore * 0.70 + titleKeywordScore * 0.30;

        return Math.max(Math.min(finalScore, 1.0), 0.1);
    }

    private List<String> extractEffectiveKeywordsForNeed(Need need) {
        if (need.getAiKeywords() != null && !need.getAiKeywords().isEmpty()) {
            return java.util.Arrays.stream(need.getAiKeywords().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(java.util.stream.Collectors.toList());
        }

        String cacheKey = "keywords|" + need.getTitle() + "|" + (need.getContent() != null ? need.getContent() : "");
        List<String> cachedKeywords = tagsCache.get(cacheKey);
        if (cachedKeywords != null) {
            return cachedKeywords;
        }

        String text = (need.getTitle() != null ? need.getTitle() : "") + " "
                + (need.getContent() != null ? need.getContent() : "");
        if (!text.trim().isEmpty()) {
            List<String> keywords = TextUtils.extractKeywordsWithHanLP(text, 10);
            tagsCache.put(cacheKey, keywords);
            return keywords;
        }

        return new ArrayList<>();
    }

    private List<String> extractEffectiveKeywordsForSupply(Supply supply) {
        if (supply.getAiKeywords() != null && !supply.getAiKeywords().isEmpty()) {
            return java.util.Arrays.stream(supply.getAiKeywords().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(java.util.stream.Collectors.toList());
        }

        String cacheKey = "keywords|" + supply.getTitle() + "|" + (supply.getContent() != null ? supply.getContent() : "");
        List<String> cachedKeywords = tagsCache.get(cacheKey);
        if (cachedKeywords != null) {
            return cachedKeywords;
        }

        String text = (supply.getTitle() != null ? supply.getTitle() : "") + " "
                + (supply.getContent() != null ? supply.getContent() : "");
        if (!text.trim().isEmpty()) {
            List<String> keywords = TextUtils.extractKeywordsWithHanLP(text, 10);
            tagsCache.put(cacheKey, keywords);
            return keywords;
        }

        return new ArrayList<>();
    }

    /**
     * 计算背景匹配分数（公司、学院）
     */
    public double calculateBackgroundScore(User u1, User u2) {
        double score = 0.0;

        if (u1.getCompany() != null && u2.getCompany() != null) {
            score += calculateCompanySimilarityScore(u1.getCompany(), u2.getCompany());
        }

        if (u1.getCollege() != null && u2.getCollege() != null) {
            score += calculateCollegeSimilarityScore(u1.getCollege(), u2.getCollege());
        }

        return Math.max(Math.min(score, 1.0), 0.1);
    }

    private double calculateCompanySimilarityScore(String company1, String company2) {
        if (company1.equals(company2)) {
            return 0.5;
        }

        String[][] industryGroups = {
                { "阿里巴巴", "腾讯", "字节跳动", "百度", "美团", "京东", "拼多多", "网易", "小米", "华为" },
                { "中国银行", "工商银行", "建设银行", "农业银行", "招商银行", "交通银行", "浦发银行", "民生银行" },
                { "中国平安", "中国人寿", "太平洋保险", "泰康保险", "新华保险" },
                { "中石油", "中石化", "中海油", "国家电网", "南方电网" },
                { "比亚迪", "宁德时代", "格力", "美的", "海尔", "联想" },
                { "比亚迪", "吉利", "长城汽车", "蔚来", "小鹏", "理想" }
        };

        for (String[] group : industryGroups) {
            boolean found1 = false, found2 = false;
            for (String company : group) {
                if (company1.contains(company) || company.contains(company1))
                    found1 = true;
                if (company2.contains(company) || company.contains(company2))
                    found2 = true;
            }
            if (found1 && found2) {
                return 0.15;
            }
        }

        String[][] relatedIndustries = {
                { "互联网", "科技", "软件", "IT", "电商" },
                { "银行", "金融", "投资", "证券", "基金" },
                { "保险", "金融", "投资" },
                { "汽车", "制造", "机械", "新能源" },
                { "医药", "医疗", "生物", "健康" },
                { "教育", "培训", "学校", "大学" }
        };

        for (String[] relatedGroup : relatedIndustries) {
            boolean found1 = false, found2 = false;
            for (String keyword : relatedGroup) {
                if (company1.contains(keyword))
                    found1 = true;
                if (company2.contains(keyword))
                    found2 = true;
            }
            if (found1 && found2) {
                return 0.10;
            }
        }

        if (hasCommonKeywords(company1, company2)) {
            return 0.05;
        }

        return 0.0;
    }

    private double calculateCollegeSimilarityScore(String college1, String college2) {
        if (college1.equals(college2)) {
            return 0.5;
        }

        String[][] collegeGroups = {
                { "计算机学院", "软件学院", "信息学院", "人工智能学院", "大数据学院", "网络安全学院" },
                { "商学院", "经济学院", "管理学院", "金融学院", "会计学院", "财政学院" },
                { "机械学院", "汽车学院", "航空航天学院", "材料学院", "能源学院", "自动化学院" },
                { "医学院", "生命科学学院", "药学院", "护理学院", "公共卫生学院" },
                { "文学院", "法学院", "新闻学院", "外语学院", "哲学学院" },
                { "数学学院", "物理学院", "化学学院", "统计学院" },
                { "艺术学院", "设计学院", "建筑学院", "传媒学院" }
        };

        for (String[] group : collegeGroups) {
            boolean found1 = false, found2 = false;
            for (String college : group) {
                if (college1.contains(college) || college.contains(college1))
                    found1 = true;
                if (college2.contains(college) || college.contains(college2))
                    found2 = true;
            }
            if (found1 && found2) {
                return 0.15;
            }
        }

        String[][] relatedFields = {
                { "计算机", "软件", "信息", "数学", "统计" },
                { "经济", "管理", "金融", "会计", "商" },
                { "机械", "汽车", "材料", "能源", "自动化" },
                { "医学", "生命", "药学", "生物", "化学" },
                { "文", "法", "新闻", "外语", "哲学" },
                { "艺术", "设计", "建筑", "传媒" }
        };

        for (String[] relatedGroup : relatedFields) {
            boolean found1 = false, found2 = false;
            for (String keyword : relatedGroup) {
                if (college1.contains(keyword))
                    found1 = true;
                if (college2.contains(keyword))
                    found2 = true;
            }
            if (found1 && found2) {
                return 0.10;
            }
        }

        if (hasCommonKeywords(college1, college2)) {
            return 0.05;
        }

        return 0.0;
    }

    private boolean hasCommonKeywords(String str1, String str2) {
        for (int len = 2; len <= Math.min(str1.length(), str2.length()); len++) {
            for (int i = 0; i <= str1.length() - len; i++) {
                String sub = str1.substring(i, i + len);
                if (str2.contains(sub)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        tagsCache.clear();
    }
}
