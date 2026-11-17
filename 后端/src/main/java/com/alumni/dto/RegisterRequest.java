package com.alumni.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 注册请求 DTO
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    private String password;

    private String nickname;

    private String email;

    /**
     * 学号（移动端需要）
     */
    private String studentId;

    /**
     * 毕业年份
     */
    private Integer graduationYear;

    /**
     * 学院
     */
    private String college;

    /**
     * 专业
     */
    private String major;

    /**
     * 学校ID
     */
    private Long universityId;

    /**
     * 专业ID
     */
    private Long majorId;
}
