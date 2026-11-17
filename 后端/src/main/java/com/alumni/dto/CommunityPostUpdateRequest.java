package com.alumni.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 更新社区帖子请求 DTO
 */
@Data
public class CommunityPostUpdateRequest {

    /**
     * 帖子ID
     */
    @NotNull(message = "帖子ID不能为空")
    private Long id;

    /**
     * 帖子内容
     */
    @Size(max = 5000, message = "内容长度不能超过5000个字符")
    private String content;

    /**
     * 图片URL列表
     */
    @Size(max = 9, message = "最多上传9张图片")
    private List<String> images;
}
