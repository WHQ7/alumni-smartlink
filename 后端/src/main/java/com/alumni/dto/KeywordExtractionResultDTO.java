package com.alumni.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 关键词提取结果传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeywordExtractionResultDTO {
    
    private List<String> keywords;
    
    private String sourceText;
    
    private String message;
}
