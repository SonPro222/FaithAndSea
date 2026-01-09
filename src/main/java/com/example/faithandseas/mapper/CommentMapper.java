package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.CommentDTO;
import com.example.faithandseas.entity.Comment;
import com.example.faithandseas.entity.User;

public class CommentMapper {
    public static CommentDTO toDTO(Comment entity) {
        if (entity == null) return null;
        CommentDTO dto = new CommentDTO();
        dto.setId(entity.getId());
        if (entity.getUser() != null) dto.setUserId(entity.getUser().getId());
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setContent(entity.getContent());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public static Comment toEntity(CommentDTO dto, User user) {
        if (dto == null) return null;
        Comment entity = new Comment();
        entity.setId(dto.getId());
        entity.setUser(user);
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        entity.setContent(dto.getContent());
        return entity;
    }
}