package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.time.LocalDateTime;

@Data @Entity @Table(name = "share_logs")
public class ShareLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "target_type", nullable = false)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    @Column(name = "platform")
    private String platform;
    @Column(name = "shared_at")
    private LocalDateTime sharedAt;
}