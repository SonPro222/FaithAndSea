package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.ViewLogDTO;
import com.example.faithandseas.entity.ViewLog;

public class ViewLogMapper {
    public static ViewLogDTO toDTO(ViewLog entity) {
        if (entity == null) return null;
        ViewLogDTO dto = new ViewLogDTO();
        dto.setId(entity.getId());
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setIpAddress(entity.getIpAddress());
        dto.setViewedAt(entity.getViewedAt());
        return dto;
    }
    public static ViewLog toEntity(ViewLogDTO dto) {
        if (dto == null) return null;
        ViewLog entity = new ViewLog();
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        entity.setIpAddress(dto.getIpAddress());
        return entity;
    }
}