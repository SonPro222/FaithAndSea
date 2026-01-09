package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;

import java.time.LocalDateTime;

@Data @Entity @Table(name = "artists")
public class Artist {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne @JoinColumn(name = "user_id", unique = true)
    private User user;
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "bio", columnDefinition = "NVARCHAR(MAX)")
    private String bio;
    @Column(name = "avatar_url")
    private String avatarUrl;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}