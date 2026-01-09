package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;

import java.time.LocalDateTime;

@Data @Entity @Table(name = "comments")
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "target_type", nullable = false)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    @Column(name = "content", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String content;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}