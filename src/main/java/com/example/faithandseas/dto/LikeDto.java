package com.example.faithandseas.dto;

import lombok.*;

import java.time.LocalDateTime;
@Data
public class LikeDTO {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private LocalDateTime createdAt;
}