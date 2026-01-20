package com.example.faithandseas.dto;

import lombok.*;

import java.math.BigDecimal;


@Data
public class ArtworkDTO {

    // ===== =====
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private Integer viewCount;
    private String artistAvatar;
    // Thêm thông tin Họa sĩ
    private Long artistId;
    private String artistName;

    // Thêm thông tin Bộ sưu tập
    private Long collectionId;
    private String collectionTitle;

    // Thêm thông tin Bài viết liên quan
    private Long postId;

    // Thêm các trường tương tác
    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;

    // ===== CHỈ THÊM MỚI =====
    private String material;     // canvas, paper, wood...
    private String medium;       // oil, acrylic, watercolor...

    private BigDecimal widthCm;
    private BigDecimal  heightCm;
    private BigDecimal  depthCm;

    private Integer yearCreated;
    private Integer heroDisplayOrder;
}
