package com.alumni.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 认证申请请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationApplyRequest {

    /**
     * 证明图片URL（单张图片）
     */
    @JsonAlias({"proofImageUrl", "idCardImage"})
    private String idCardImage;

    /**
     * 证明图片URL列表（多张图片）
     * 如果前端传递的是数组，取第一个元素
     */
    @JsonAlias("proofImages")
    private List<String> proofImages;

    /**
     * 认证说明
     */
    private String description;

    /**
     * 获取有效的图片URL
     * 优先使用 proofImages 列表的第一个元素，其次使用 idCardImage
     */
    public String getEffectiveImageUrl() {
        if (proofImages != null && !proofImages.isEmpty()) {
            return proofImages.get(0);
        }
        if (idCardImage != null && !idCardImage.isEmpty()) {
            return idCardImage;
        }
        return null;
    }
}
