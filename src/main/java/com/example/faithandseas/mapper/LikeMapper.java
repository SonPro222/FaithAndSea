package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.LikeDTO;
import com.example.faithandseas.entity.Like;
import com.example.faithandseas.entity.User;

public class LikeMapper {
    public static LikeDTO toDTO(Like entity) {
        if (entity == null) return null;
        LikeDTO dto = new LikeDTO();
        dto.setId(entity.getId());
        if (entity.getUser() != null) dto.setUserId(entity.getUser().getId());
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static Like toEntity(LikeDTO dto, User user) {
        if (dto == null) return null;
        Like entity = new Like();
        entity.setUser(user);
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        return entity;
    }
}