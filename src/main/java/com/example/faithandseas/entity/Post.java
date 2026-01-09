package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.time.LocalDateTime;

@Data @Entity @Table(name = "posts")
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "title", nullable = false)
    private String title;
    @Column(name = "content", columnDefinition = "NVARCHAR(MAX)")
    private String content;
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;
    @ManyToOne @JoinColumn(name = "artist_id")
    private Artist artist;
    @ManyToOne @JoinColumn(name = "created_by", nullable = false)
    private User creator;
    @Column(name = "view_count")
    private Integer viewCount;
    @Column(name = "status")
    private String status;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}