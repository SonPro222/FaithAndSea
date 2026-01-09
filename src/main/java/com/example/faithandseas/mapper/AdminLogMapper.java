package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.AdminLogDTO;
import com.example.faithandseas.entity.AdminLog;
import com.example.faithandseas.entity.User;


public class AdminLogMapper {
    public static AdminLogDTO toDTO(AdminLog entity) {
        if (entity == null) return null;
        AdminLogDTO dto = new AdminLogDTO();
        dto.setId(entity.getId());
        if (entity.getAdmin() != null) dto.setAdminId(entity.getAdmin().getId());
        dto.setAction(entity.getAction());
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static AdminLog toEntity(AdminLogDTO dto, User admin) {
        if (dto == null) return null;
        AdminLog entity = new AdminLog();
        entity.setAdmin(admin);
        entity.setAction(dto.getAction());
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        return entity;
    }
}