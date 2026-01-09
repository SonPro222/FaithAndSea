package com.example.faithandseas.dto;

import lombok.*;

import java.time.LocalDateTime;
@Data
public class CommentDTO {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private String content;
    private LocalDateTime createdAt;
}