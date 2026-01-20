package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.PostDTO;
import com.example.faithandseas.entity.*;

public class PostMapper {

    public static PostDTO toDTO(Post entity) {
        if (entity == null) return null;

        PostDTO dto = new PostDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setStatus(entity.getStatus());
        dto.setViewCount(entity.getViewCount());
        dto.setCreatedAt(entity.getCreatedAt()); // Đừng quên cái này để Vue không bị Invalid Date

        // LOGIC CHỌN HÌNH ẢNH ĐẠI DIỆN
        if (entity.getArtwork() != null) {
            // Nếu bài viết về Tác phẩm -> Lấy ảnh tác phẩm
            dto.setArtworkId(entity.getArtwork().getId());
            dto.setImageUrl(entity.getArtwork().getImageUrl());
            dto.setArtwork(ArtworkMapper.toDTO(entity.getArtwork()));
        }

        else if (entity.getCollection() != null) {
            dto.setCollectionId(entity.getCollection().getId());
            dto.setImageUrl(entity.getCollection().getThumbnailUrl());
            dto.setCollection(CollectionMapper.toDTO(entity.getCollection()));
        }
        else if (entity.getArtist() != null) {
            // Nếu bài viết về Họa sĩ (VD: Chặng đường nghệ thuật) -> Lấy avatar họa sĩ
            dto.setImageUrl(entity.getArtist().getAvatarUrl());
        }

        if (entity.getArtist() != null) {
            dto.setArtistId(entity.getArtist().getId());
        }
        if (entity.getCreator() != null) {
            dto.setCreatedBy(entity.getCreator().getId());
        }

        return dto;
    }

    public static Post toEntity(PostDTO dto, Artist artist, User creator, Artwork artwork, Collection collection) {
        if (dto == null) return null;

        Post entity = new Post();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        entity.setContent(dto.getContent());
        entity.setStatus(dto.getStatus());
        entity.setViewCount(dto.getViewCount());

        // Set các quan hệ từ tham số truyền vào (thường lấy từ DB trước khi map)
        entity.setArtist(artist);
        entity.setCreator(creator);
        entity.setArtwork(artwork);
        entity.setCollection(collection);

        return entity;
    }
}