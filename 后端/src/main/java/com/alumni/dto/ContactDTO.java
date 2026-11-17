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
public class ContactDTO {
    private Long contactId;
    private String contactName;
    private String contactAvatar;
    private String college;
    private String major;
    private String company;
    private String position;
    private LocalDateTime connectedAt;
}
