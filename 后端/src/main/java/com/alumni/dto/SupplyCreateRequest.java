package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 创建供给请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplyCreateRequest {
    
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    @Size(max = 2000, message = "内容长度不能超过2000个字符")
    private String content;
    
    private String category;
    
    private String tags;
    
    @Size(max = 100, message = "地点长度不能超过100个字符")
    private String location;
}
