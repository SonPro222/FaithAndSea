package com.example.faithandseas.dto;

import lombok.*;

import java.time.LocalDateTime;
@Data
public class ArtistDTO {
    private Long id;
    private Long userId;
    private String name;
    private String bio;
    private String avatarUrl;
    private LocalDateTime createdAt;
}