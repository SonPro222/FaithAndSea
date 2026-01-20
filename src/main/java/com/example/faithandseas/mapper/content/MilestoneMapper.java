package com.example.faithandseas.mapper.content;


import com.example.faithandseas.dto.content.MilestoneDTO;
import com.example.faithandseas.entity.content.Milestone;

public class MilestoneMapper {

    public static MilestoneDTO toDTO(Milestone entity) {
        if (entity == null) return null;

        MilestoneDTO dto = new MilestoneDTO();
        dto.setId(entity.getId());
        dto.setEventYear(entity.getEventYear());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setImageUrl(entity.getImageUrl());
        return dto;
    }

    public static Milestone toEntity(MilestoneDTO dto) {
        if (dto == null) return null;

        Milestone entity = new Milestone();
        entity.setId(dto.getId());
        entity.setEventYear(dto.getEventYear());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());
        return entity;
    }
}