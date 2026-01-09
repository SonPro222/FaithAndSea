package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.time.LocalDateTime;

@Data @Entity @Table(name = "artworks")
public class Artwork {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "title", nullable = false)
    private String title;
    @Column(name = "description", columnDefinition = "NVARCHAR(MAX)")
    private String description;
    @Column(name = "image_url", nullable = false)
    private String imageUrl;
    @ManyToOne @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;
    @ManyToOne @JoinColumn(name = "collection_id")
    private Collection collection;
    @Column(name = "view_count")
    private Integer viewCount;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}