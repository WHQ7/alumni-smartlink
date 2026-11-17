package com.alumni.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 创建社区帖子请求 DTO
 */
@Data
public class CommunityPostCreateRequest {

    /**
     * 帖子内容
     */
    @NotBlank(message = "内容不能为空")
    @Size(max = 5000, message = "内容长度不能超过5000个字符")
    private String content;

    /**
     * 图片URL列表
     */
    @Size(max = 9, message = "最多上传9张图片")
    private List<String> images;
}
