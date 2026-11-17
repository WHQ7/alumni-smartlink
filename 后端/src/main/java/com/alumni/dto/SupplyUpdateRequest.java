package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 更新供给请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplyUpdateRequest {
    
    @NotNull(message = "ID不能为空")
    private Integer id;
    
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;
    
    @Size(max = 2000, message = "内容长度不能超过2000个字符")
    private String content;
    
    private String category;
    
    private String tags;
}
