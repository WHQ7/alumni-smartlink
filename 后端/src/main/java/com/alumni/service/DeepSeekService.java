package com.alumni.service;

import com.alumni.config.DeepSeekConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DeepSeek AI 服务
 * 提供 AI 对话、关键词提取、标签生成、匹配描述生成等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekService {

    private final DeepSeekConfig deepSeekConfig;
    private final HanLPService hanLPService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private RestTemplate restTemplate;

    private static final int MAX_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 1000;
    private static final int DEFAULT_TIMEOUT = 60000;

    @PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = deepSeekConfig.getTimeout() != null ? deepSeekConfig.getTimeout() : DEFAULT_TIMEOUT;
        factory.setConnectTimeout(15000);
        factory.setReadTimeout(timeout);
        this.restTemplate = new RestTemplate(factory);
        log.info("DeepSeekService initialized with timeout: {}ms, connectTimeout: 15000ms", timeout);
    }

    /**
     * AI 对话功能
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @return AI 响应内容
     */
    public String chat(String systemPrompt, String userMessage) {
        return chatWithRetry(systemPrompt, userMessage, 0);
    }

    /**
     * AI助手专用对话功能
     *
     * @param userMessage 用户消息
     * @param context     匹配上下文信息
     * @return AI 响应内容
     */
    public String chatWithAssistant(String userMessage, List<Map<String, Object>> context) {
        String systemPrompt = """
                你是校友合作对接平台的AI匹配助手。你的职责是帮助用户理解智能匹配系统并解答相关问题。

                ## 回答要求
                1. **精简明了**：回答控制在100字以内，直击要点
                2. **结构清晰**：使用换行分隔不同要点，重要信息用**加粗**标注
                3. **友好专业**：语气亲切但专业，避免过于口语化

                ## 常见问题回答模板

                ### 如何提高匹配度？
                • 完善帖子标题和描述，突出核心需求/能力
                • 添加准确的标签，便于系统分类
                • 选择正确的类别（需求/供给）
                • 定期更新内容，保持活跃度

                ### 匹配分数计算方式
                匹配分数由四个维度加权计算：
                • **类别匹配**（20%）：需求vs供给的对应关系
                • **标签匹配**（40%）：标签重合程度
                • **AI关键词**（30%）：语义相似度分析
                • **背景匹配**（10%）：用户背景相关性

                ### 如何发布需求或供给？
                1. 点击导航栏「发布」按钮
                2. 选择类型（我需要资源/我能提供资源）
                3. 填写标题、类别、描述
                4. 系统自动提取标签和关键词
                5. 发布后自动进入匹配队列

                ## 注意事项
                - 如果用户问题与平台功能无关，礼貌引导回主题
                - 如果有匹配上下文，结合具体数据给出建议
                - 始终保持积极正面的态度
                """;
        
        String contextInfo = "";
        if (context != null && !context.isEmpty()) {
            StringBuilder sb = new StringBuilder("\n\n当前用户匹配上下文：\n");
            for (int i = 0; i < Math.min(context.size(), 3); i++) {
                Map<String, Object> match = context.get(i);
                sb.append(String.format("%d. %s (匹配度: %d%%)\n", 
                    i + 1, 
                    match.get("title"), 
                    match.get("matchScore")));
            }
            contextInfo = sb.toString();
        }
        
        return chat(systemPrompt, userMessage + contextInfo);
    }

    /**
     * 带重试机制的 AI 对话
     */
    private String chatWithRetry(String systemPrompt, String userMessage, int retryCount) {
        if (retryCount >= MAX_RETRIES) {
            log.error("DeepSeek API call failed after {} retries", MAX_RETRIES);
            return null;
        }

        long startTime = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepSeekConfig.getApiKey());

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", userMessage));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepSeekConfig.getModel());
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            String url = deepSeekConfig.getApiUrl();
            log.info("Calling DeepSeek API: {} (attempt {})", url, retryCount + 1);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class);

            long elapsed = System.currentTimeMillis() - startTime;
            log.info("DeepSeek API response received in {}ms, status: {}", elapsed, response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    String content = choices.get(0).path("message").path("content").asText();
                    log.debug("DeepSeek API response content length: {}", content.length());
                    return content;
                }
            }

            log.error("DeepSeek API response error: status={}, body={}", response.getStatusCode(), response.getBody());
            return null;

        } catch (org.springframework.web.client.ResourceAccessException e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("DeepSeek API timeout/connection error after {}ms (attempt {}): {}", elapsed, retryCount + 1, e.getMessage());
            
            if (e.getMessage() != null && e.getMessage().contains("timed out")) {
                log.error("Request timed out - consider increasing timeout configuration");
            } else if (e.getMessage() != null && e.getMessage().contains("Connection refused")) {
                log.error("Connection refused - check if API endpoint is accessible");
            } else if (e.getMessage() != null && e.getMessage().contains("UnknownHostException")) {
                log.error("Unknown host - DNS resolution failed for api.deepseek.com");
            }

            if (retryCount < MAX_RETRIES - 1) {
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                return chatWithRetry(systemPrompt, userMessage, retryCount + 1);
            }
            return null;
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("Error calling DeepSeek API after {}ms (attempt {}): {} - {}", 
                elapsed, retryCount + 1, e.getClass().getSimpleName(), e.getMessage());

            if (retryCount < MAX_RETRIES - 1) {
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                return chatWithRetry(systemPrompt, userMessage, retryCount + 1);
            }
            return null;
        }
    }

    /**
     * 提取关键词
     *
     * @param title       标题
     * @param category    分类
     * @param description 描述
     * @return 关键词字符串（逗号分隔）
     */
    public String extractKeywords(String title, String category, String description) {
        String systemPrompt = """
                你是一个关键词提取专家。请从以下帖子中提取5-10个关键词，用逗号分隔。

                要求：
                1. 提取最核心、最具代表性的关键词
                2. 优先提取专业技能、行业术语
                3. 关键词要简洁（2-6个字）
                4. 直接输出关键词，用逗号分隔，不要其他内容

                示例输出：Java,微服务,分布式,高并发,系统架构
                """;

        String userMessage = String.format("""
                标题：%s
                类别：%s
                描述：%s

                请提取关键词。
                """,
                title != null ? title : "无",
                category != null ? category : "无",
                description != null ? description : "无");

        String response = chat(systemPrompt, userMessage);

        if (response == null) {
            log.warn("DeepSeek keyword extraction failed, falling back to HanLP");
            List<String> keywords = hanLPService.extractKeywords(
                    (title != null ? title : "") + " " + (description != null ? description : ""), 10);
            return String.join(",", keywords);
        }

        String cleaned = response.replace("\n", "").replace("，", ",").trim();
        if (cleaned.length() > 500) {
            cleaned = cleaned.substring(0, 500);
        }

        return cleaned;
    }

    /**
     * 提取关键词列表
     */
    public List<String> extractKeywordsList(String title, String description) {
        String keywordsStr = extractKeywords(title, null, description);
        if (keywordsStr == null || keywordsStr.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(keywordsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 生成标签
     *
     * @param title       标题
     * @param category    分类
     * @param description 描述
     * @return 标签字符串（逗号分隔）
     */
    public String generateTags(String title, String category, String description) {
        String systemPrompt = """
                你是一个标签提取专家。请从以下帖子中提取3-5个合适的标签，用逗号分隔。

                标签要求：
                1. 标签应该简洁、概括性强，便于分类和搜索
                2. 优先提取：技能类（如Java、Python）、领域类（如创业、投资）、服务类（如教学、指导）
                3. 标签要准确反映帖子主题，不要过于宽泛
                4. 每个标签2-6个字
                5. 直接输出标签，用逗号分隔，不要其他任何内容

                示例：
                - "想学软笔书法" -> 书法,软笔,学习,艺术
                - "招聘Java后端工程师" -> Java,后端,招聘,开发
                - "寻找创业合伙人" -> 创业,合伙人,投资
                - "书法教学服务" -> 书法,教学,艺术培训
                """;

        String userMessage = String.format("""
                标题：%s
                类别：%s
                描述：%s

                请提取合适的标签。
                """,
                title != null ? title : "无",
                category != null ? category : "无",
                description != null ? description : "无");

        String response = chat(systemPrompt, userMessage);

        if (response == null) {
            log.warn("DeepSeek tag generation failed, falling back to HanLP");
            return hanLPService.extractTags(title, description);
        }

        String cleaned = response.replace("\n", "").replace("，", ",").trim();
        // 移除可能的序号前缀
        cleaned = cleaned.replaceAll("^\\d+[.、]\\s*", "");
        if (cleaned.length() > 200) {
            cleaned = cleaned.substring(0, 200);
        }

        return cleaned;
    }

    /**
     * 生成匹配描述
     *
     * @param sourceTitle       源帖子标题
     * @param sourceCategory    源帖子分类
     * @param sourceTags        源帖子标签
     * @param sourceDesc        源帖子描述
     * @param targetTitle       目标帖子标题
     * @param targetCategory    目标帖子分类
     * @param targetTags        目标帖子标签
     * @param targetDesc        目标帖子描述
     * @param matchScore        匹配分数
     * @return 匹配描述
     */
    public String generateMatchmakingDescription(
            String sourceTitle, String sourceCategory, String sourceTags, String sourceDesc,
            String targetTitle, String targetCategory, String targetTags, String targetDesc,
            int matchScore) {

        String systemPrompt = """
                你是一位专业、客观的校友资源匹配分析助手。请深入分析两个帖子的实际内容，提供有价值的匹配分析。

                ## 核心要求
                1. **分析内容本身**：不要分析"标签匹配度"、"类别匹配"等技术术语，而是分析帖子的实际内容
                2. **字数要求**：至少四到五句话，总字数控制在150-250字
                3. **客观真实**：实事求是地评价，既要指出优势也要指出不足

                ## 分析框架
                ### 第一部分：匹配原因分析（1-2句）
                - 分析双方帖子的核心内容是什么
                - 说明为什么这两个帖子可能适合对接合作

                ### 第二部分：项目优势（1-2句）
                - 从对方帖子的描述中，具体指出对方能提供什么资源/服务
                - 这些资源/服务如何能够满足你的需求

                ### 第三部分：潜在不足（1-2句）
                - 客观指出对方描述中可能存在的不足或模糊之处
                - 提醒在对接时需要进一步确认的具体事项

                ## 语言风格
                - 用"你"指代第一个帖子的发布者，用"对方"指代第二个帖子
                - 直接引用帖子中的具体内容关键词，不要说"帖子A"、"帖子B"
                - 语言专业但亲切，像朋友之间的客观建议
                - 直接输出分析内容，不要加任何标题或格式标记
                """;

        String userMessage = String.format("""
                请分析以下两个帖子的匹配情况（匹配度：%d%%）：

                【你的帖子】
                标题：%s
                内容描述：%s

                【对方的帖子】
                标题：%s
                内容描述：%s

                请深入分析这两个帖子的实际内容，说明匹配原因、对方能提供的优势、以及需要注意的事项。
                """,
                matchScore,
                sourceTitle != null ? sourceTitle : "无",
                sourceDesc != null ? (sourceDesc.length() > 300 ? sourceDesc.substring(0, 300) + "..." : sourceDesc) : "无",
                targetTitle != null ? targetTitle : "无",
                targetDesc != null ? (targetDesc.length() > 300 ? targetDesc.substring(0, 300) + "..." : targetDesc) : "无");

        String response = chat(systemPrompt, userMessage);

        if (response == null) {
            return "双方内容存在一定相关性。从描述来看，双方可能有合作空间，建议进一步沟通了解详情。但需要注意双方描述的详细程度可能存在差异，建议在对接时确认具体合作细节和时间安排。";
        }

        String cleaned = response.replace("\n", " ").trim();
        if (cleaned.length() > 300) {
            cleaned = cleaned.substring(0, 297) + "...";
        }

        return cleaned;
    }

    /**
     * 分析匹配结果
     *
     * @param demandInfo 需求信息
     * @param supplyInfo 供给信息
     * @return 匹配分析结果
     */
    public MatchResult analyzeMatch(String demandInfo, String supplyInfo) {
        String systemPrompt = """
                你是一个专业的校友资源匹配助手。你的任务是根据需求方和供给方的信息，分析他们的匹配程度。

                请按以下JSON格式返回分析结果（只返回JSON，不要其他内容）：
                {
                    "score": 匹配分数(0-100的整数),
                    "reasons": ["匹配理由1", "匹配理由2", ...],
                    "suggestions": ["建议1", "建议2", ...],
                    "keyMatches": ["关键匹配点1", "关键匹配点2", ...]
                }

                分析维度：
                1. 技能/专业匹配度
                2. 行业/领域相关性
                3. 地理位置便利性
                4. 时间安排兼容性
                5. 合作潜力评估
                """;

        String userMessage = String.format("""
                请分析以下需求与供给的匹配程度：

                【需求方信息】
                %s

                【供给方信息】
                %s

                请给出详细的匹配分析和建议。
                """, demandInfo, supplyInfo);

        String response = chat(systemPrompt, userMessage);

        if (response == null) {
            return new MatchResult(50, List.of("AI分析暂时不可用"), List.of(), List.of());
        }

        try {
            String jsonStr = response;
            if (response.contains("```json")) {
                jsonStr = response.substring(response.indexOf("{"), response.lastIndexOf("}") + 1);
            } else if (response.contains("```")) {
                jsonStr = response.substring(response.indexOf("{"), response.lastIndexOf("}") + 1);
            }

            JsonNode root = objectMapper.readTree(jsonStr);

            int score = root.path("score").asInt(50);
            List<String> reasons = parseStringArray(root.path("reasons"));
            List<String> suggestions = parseStringArray(root.path("suggestions"));
            List<String> keyMatches = parseStringArray(root.path("keyMatches"));

            return new MatchResult(score, reasons, suggestions, keyMatches);

        } catch (Exception e) {
            log.error("Error parsing AI response", e);
            return new MatchResult(50, List.of("匹配分析完成"), List.of(), List.of());
        }
    }

    /**
     * 计算关键词匹配分数
     */
    public int calculateAiKeywordScore(String sourceTitle, String sourceDesc, String targetTitle, String targetDesc) {
        KeywordMatchResult result = extractAndMatchKeywords(sourceTitle, sourceDesc, targetTitle, targetDesc);
        return result.score();
    }

    /**
     * 提取并匹配关键词
     */
    public KeywordMatchResult extractAndMatchKeywords(String sourceTitle, String sourceDesc,
            String targetTitle, String targetDesc) {

        List<String> sourceKeywords = extractKeywordsList(sourceTitle, sourceDesc);
        List<String> targetKeywords = extractKeywordsList(targetTitle, targetDesc);

        List<String> commonKeywords = new ArrayList<>(sourceKeywords);
        commonKeywords.retainAll(targetKeywords);

        int maxSize = Math.max(sourceKeywords.size(), targetKeywords.size());
        int score = maxSize > 0 ? (int) ((double) commonKeywords.size() / maxSize * 100) : 0;

        String description = generateKeywordMatchDescription(sourceKeywords, targetKeywords, commonKeywords, score);

        return new KeywordMatchResult(sourceKeywords, targetKeywords, commonKeywords, score, description);
    }

    /**
     * 生成关键词匹配描述
     */
    private String generateKeywordMatchDescription(List<String> sourceKeywords, List<String> targetKeywords,
            List<String> commonKeywords, int score) {

        if (commonKeywords.isEmpty()) {
            return "双方关键词无交集，匹配度较低";
        }

        String commonStr = String.join("、", commonKeywords);

        if (score >= 80) {
            return String.format("高度匹配！双方共同关键词：%s，匹配度%d%%", commonStr, score);
        } else if (score >= 60) {
            return String.format("较好匹配，共同关键词：%s，匹配度%d%%", commonStr, score);
        } else if (score >= 40) {
            return String.format("部分匹配，共同关键词：%s，匹配度%d%%", commonStr, score);
        } else {
            return String.format("少量匹配，共同关键词：%s，匹配度%d%%", commonStr, score);
        }
    }

    /**
     * 解析 JSON 字符串数组
     */
    private List<String> parseStringArray(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode item : node) {
                result.add(item.asText());
            }
        }
        return result;
    }

    /**
     * 匹配结果记录
     */
    public record MatchResult(
            int score,
            List<String> reasons,
            List<String> suggestions,
            List<String> keyMatches) {
    }

    /**
     * 关键词匹配结果记录
     */
    public record KeywordMatchResult(
            List<String> sourceKeywords,
            List<String> targetKeywords,
            List<String> commonKeywords,
            int score,
            String description) {
    }
}
