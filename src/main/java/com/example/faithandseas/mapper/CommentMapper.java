package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.CommentDTO;
import com.example.faithandseas.entity.Comment;
import com.example.faithandseas.entity.User;

public class CommentMapper {
    public static CommentDTO toDTO(Comment entity) {
        if (entity == null) return null;
        CommentDTO dto = new CommentDTO();
        dto.setId(entity.getId());
        User user = entity.getUser();

        if (user != null) {
            // Tất cả các thông tin liên quan đến user phải nằm trong block IF này
            dto.setUserId(user.getId());
            dto.setUserName(user.getFullName());
            dto.setUserAvatar(user.getAvatarUrl());
        }
        dto.setTargetType(entity.getTargetType());
        dto.setTargetId(entity.getTargetId());
        dto.setContent(entity.getContent());
        dto.setCreatedAt(entity.getCreatedAt());
        if (entity.getParent() != null) {
            dto.setParentId(entity.getParent().getId());
        }
        return dto;
    }
    public static Comment toEntity(CommentDTO dto, User user, Comment parent) {
        if (dto == null) return null;
        Comment entity = new Comment();
        entity.setId(dto.getId());
        entity.setUser(user);
        entity.setTargetType(dto.getTargetType());
        entity.setTargetId(dto.getTargetId());
        entity.setContent(dto.getContent());
        entity.setParent(parent);
        return entity;
    }
}