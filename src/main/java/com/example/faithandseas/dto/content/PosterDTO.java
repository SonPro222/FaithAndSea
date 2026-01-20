package com.example.faithandseas.dto.content;

import lombok.Data;

@Data
public class PosterDTO {
    private Long id;
    private String mainTitle;
    private String subTitle;
    private String content;
    private String artistName;
    private String location;
    private String eventTime;
    private String imageUrl;
    private String textColor;
    private String contentPosition;
}