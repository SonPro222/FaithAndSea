package com.example.faithandseas.dto;


import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CollectionDTO {
    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private LocalDateTime createdAt;
}