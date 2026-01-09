package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.time.LocalDateTime;

@Data @Entity @Table(name = "admin_logs")
public class AdminLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "admin_id", nullable = false)
    private User admin;
    @Column(name = "action", nullable = false)
    private String action;
    @Column(name = "target_type")
    private String targetType;
    @Column(name = "target_id")
    private Long targetId;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
