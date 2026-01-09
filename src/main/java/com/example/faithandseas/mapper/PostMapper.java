package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.PostDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Post;
import com.example.faithandseas.entity.User;

public class PostMapper {
    public static PostDTO toDTO(Post entity) {
        if (entity == null) return null;
        PostDTO dto = new PostDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setThumbnailUrl(entity.getThumbnailUrl());
        if (entity.getArtist() != null) dto.setArtistId(entity.getArtist().getId());
        if (entity.getCreator() != null) dto.setCreatedBy(entity.getCreator().getId());
        dto.setStatus(entity.getStatus());
        dto.setViewCount(entity.getViewCount());
        return dto;
    }
    public static Post toEntity(PostDTO dto, Artist artist, User creator) {
        if (dto == null) return null;
        Post entity = new Post();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setContent(dto.getContent());
        entity.setThumbnailUrl(dto.getThumbnailUrl());
        entity.setArtist(artist);
        entity.setCreator(creator);
        entity.setStatus(dto.getStatus());
        entity.setViewCount(dto.getViewCount());
        return entity;
    }
}