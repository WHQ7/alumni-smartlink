package com.alumni.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HotProjectDTO {

    private Integer id;
    private String type;
    private String title;
    private String content;
    private String category;
    private String status;
    private Integer viewCount;
    private Long userId;
    private String userNickname;
    private String userCollege;
    private String userAvatar;
    private LocalDateTime createdAt;
}
