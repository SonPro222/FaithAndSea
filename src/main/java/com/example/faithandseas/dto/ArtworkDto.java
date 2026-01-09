package com.example.faithandseas.dto;

import lombok.*;

@Data
public class ArtworkDTO {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private Long artistId;
    private Long collectionId;
    private Integer viewCount;
}