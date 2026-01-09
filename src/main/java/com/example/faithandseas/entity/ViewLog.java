package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.time.LocalDateTime;

@Data @Entity @Table(name = "view_logs")
public class ViewLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "target_type", nullable = false)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    @Column(name = "ip_address")
    private String ipAddress;
    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;
}