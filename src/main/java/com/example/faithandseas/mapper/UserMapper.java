package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.entity.User;

public class UserMapper {
    public static UserDTO toDTO(User entity) {
        if (entity == null) return null;
        UserDTO dto = new UserDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setFullName(entity.getFullName());
        dto.setAvatarUrl(entity.getAvatarUrl());
        dto.setProvider(entity.getProvider());
        dto.setProviderId(entity.getProviderId());
        dto.setRole(entity.getRole());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static User toEntity(UserDTO dto) {
        if (dto == null) return null;
        User entity = new User();
        entity.setId(dto.getId());
        entity.setEmail(dto.getEmail());
        entity.setFullName(dto.getFullName());
        entity.setAvatarUrl(dto.getAvatarUrl());
        entity.setProvider(dto.getProvider());
        entity.setProviderId(dto.getProviderId());
        entity.setRole(dto.getRole());
        entity.setStatus(dto.getStatus());
        entity.setCreatedAt(dto.getCreatedAt());
        return entity;
    }
}