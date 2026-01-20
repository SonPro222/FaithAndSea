package com.example.faithandseas.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CommentDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;

    private String targetType;
    private Long targetId;
    private String content;
    private LocalDateTime createdAt;
    private Long parentId; // ID của comment cha (nếu có)
    private List<CommentDTO> replies = new ArrayList<>();
}