package com.example.faithandseas.dto.content;


import lombok.Data;

@Data
public class MilestoneDTO {
    private Long id;
    private Integer eventYear;
    private String title;
    private String description;
    private String imageUrl;
}