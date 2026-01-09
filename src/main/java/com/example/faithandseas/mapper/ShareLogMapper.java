package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.ShareLogDTO;
import com.example.faithandseas.entity.ShareLog;
import com.example.faithandseas.entity.User;

public class ShareLogMapper {
    public static ShareLogDTO toDTO(ShareLog entity) {
        if (entity == null) return null;
        ShareLogDTO dto = new ShareLogDTO();
        dto.setId(entity.getId());
        if (entity.getUser() != null) dto.setUserId(entity.getUser().getId());
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setPlatform(entity.getPlatform());
        dto.setSharedAt(entity.getSharedAt());
        return dto;
    }
    public static ShareLog toEntity(ShareLogDTO dto, User user) {
        if (dto == null) return null;
        ShareLog entity = new ShareLog();
        entity.setUser(user);
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        entity.setPlatform(dto.getPlatform());
        return entity;
    }
}