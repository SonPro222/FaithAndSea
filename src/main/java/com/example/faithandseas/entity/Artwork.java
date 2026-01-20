package com.example.faithandseas.entity;

import jakarta.persistence.*;

import lombok.Data;


import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "artworks")
public class Artwork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    // ===== Thông tin nghệ thuật =====
    @Column(name = "material", length = 100)
    private String material;      // canvas, paper, wood...

    @Column(name = "medium", length = 100)
    private String medium;        // oil, acrylic, watercolor...

    @Column(name = "width_cm", precision = 6, scale = 2)
    private BigDecimal widthCm;

    @Column(name = "height_cm", precision = 6, scale = 2)
    private BigDecimal  heightCm;

    @Column(name = "depth_cm", precision = 6, scale = 2)
    private BigDecimal  depthCm;

    @Column(name = "year_created")
    private Integer yearCreated;
    // ==============================
    @Column(name = "hero_display_order")
    private Integer heroDisplayOrder = 0;
    // 👆👆👆
    @ManyToOne
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @ManyToOne
    @JoinColumn(name = "collection_id")
    private Collection collection;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
