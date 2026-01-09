package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Collection;


public class ArtworkMapper {
    public static ArtworkDTO toDTO(Artwork entity) {
        if (entity == null) return null;
        ArtworkDTO dto = new ArtworkDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setImageUrl(entity.getImageUrl());
        if (entity.getArtist() != null) dto.setArtistId(entity.getArtist().getId());
        if (entity.getCollection() != null) dto.setCollectionId(entity.getCollection().getId());
        dto.setViewCount(entity.getViewCount());
        return dto;
    }
    public static Artwork toEntity(ArtworkDTO dto, Artist artist, Collection collection) {
        if (dto == null) return null;
        Artwork entity = new Artwork();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());
        entity.setArtist(artist);
        entity.setCollection(collection);
        entity.setViewCount(dto.getViewCount());
        return entity;
    }
}