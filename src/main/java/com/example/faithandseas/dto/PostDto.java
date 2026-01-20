package com.example.faithandseas.dto;


import lombok.*;


import java.time.LocalDateTime;

@Data
public class PostDTO {
    private Long id;
    private String title;
    private String content;
    private Long artistId;
    private ArtworkDTO artwork;
    private CollectionDTO collection;
    private Long createdBy;
    private String status;
    private Integer viewCount;
    // Hai trường quan trọng bổ sung

    private Long artworkId;
    private Long collectionId;

    private String imageUrl; // Ảnh đại diện dựa theo loại bài viết
    private LocalDateTime createdAt;
}