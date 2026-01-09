package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.ArtistDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.User;

public class ArtistMapper {
    public static ArtistDTO toDTO(Artist entity) {
        if (entity == null) return null;
        ArtistDTO dto = new ArtistDTO();
        dto.setId(entity.getId());
        if (entity.getUser() != null) dto.setUserId(entity.getUser().getId());
        dto.setName(entity.getName());
        dto.setBio(entity.getBio());
        dto.setAvatarUrl(entity.getAvatarUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static Artist toEntity(ArtistDTO dto, User user) {
        if (dto == null) return null;
        Artist entity = new Artist();
        entity.setId(dto.getId());
        entity.setUser(user);
        entity.setName(dto.getName());
        entity.setBio(dto.getBio());
        entity.setAvatarUrl(dto.getAvatarUrl());
        entity.setCreatedAt(dto.getCreatedAt());
        return entity;
    }
}