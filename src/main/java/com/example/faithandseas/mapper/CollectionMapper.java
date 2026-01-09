package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.CollectionDTO;
import com.example.faithandseas.entity.Collection;


public class CollectionMapper {
    public static CollectionDTO toDTO(Collection entity) {
        if (entity == null) return null;
        CollectionDTO dto = new CollectionDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setThumbnailUrl(entity.getThumbnailUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static Collection toEntity(CollectionDTO dto) {
        if (dto == null) return null;
        Collection entity = new Collection();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setThumbnailUrl(dto.getThumbnailUrl());
        entity.setCreatedAt(dto.getCreatedAt());
        return entity;
    }
}