package com.example.faithandseas.dto;


import lombok.*;

import java.time.LocalDateTime;

@Data
public class AdminLogDTO {
    private Long id;
    private Long adminId;
    private String action;
    private String targetType;
    private Long targetId;
    private LocalDateTime createdAt;
}