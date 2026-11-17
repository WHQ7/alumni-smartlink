package com.alumni.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * AI 对话请求
 */
@Data
public class AIChatRequest {
    /**
     * 用户消息
     */
    @NotBlank(message = "消息不能为空")
    private String message;

    /**
     * 上下文信息（匹配结果列表）
     */
    private List<Map<String, Object>> context;
}
