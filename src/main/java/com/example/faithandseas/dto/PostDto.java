package com.example.faithandseas.dto;


import lombok.*;


import java.time.LocalDateTime;

@Data
public class PostDTO {
    private Long id;
    private String title;
    private String content;
    private String thumbnailUrl;
    private Long artistId;
    private Long createdBy;
    private String status;
    private Integer viewCount;
}