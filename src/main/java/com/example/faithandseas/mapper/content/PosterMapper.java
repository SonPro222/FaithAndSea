package com.example.faithandseas.mapper.content;

import com.example.faithandseas.dto.content.PosterDTO;
import com.example.faithandseas.entity.content.Poster;

public class PosterMapper {
    public static PosterDTO toDTO(Poster entity) {
        if (entity == null) return null;
        PosterDTO dto = new PosterDTO();
        dto.setId(entity.getId());
        dto.setMainTitle(entity.getMainTitle());
        dto.setSubTitle(entity.getSubTitle());
        dto.setContent(entity.getContent());
        dto.setArtistName(entity.getArtistName());
        dto.setLocation(entity.getLocation());
        dto.setEventTime(entity.getEventTime());
        dto.setImageUrl(entity.getImageUrl());
        dto.setTextColor(entity.getTextColor());
        dto.setContentPosition(entity.getContentPosition());
        return dto;
    }

    public static Poster toEntity(PosterDTO dto) {
        if (dto == null) return null;
        Poster entity = new Poster();
        entity.setId(dto.getId());
        entity.setMainTitle(dto.getMainTitle());
        entity.setSubTitle(dto.getSubTitle());
        entity.setContent(dto.getContent());
        entity.setArtistName(dto.getArtistName());
        entity.setLocation(dto.getLocation());
        entity.setEventTime(dto.getEventTime());
        entity.setImageUrl(dto.getImageUrl());
        entity.setTextColor(dto.getTextColor());
        entity.setContentPosition(dto.getContentPosition());
        return entity;
    }
}