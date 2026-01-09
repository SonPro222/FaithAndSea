package com.example.faithandseas.dto;


import lombok.*;

import java.time.LocalDateTime;
@Data
public class ShareLogDTO {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private String platform;
    private LocalDateTime sharedAt;
}