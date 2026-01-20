//package com.example.faithandseas.mapper;
//
//import com.example.faithandseas.dto.ArtworkDTO;
//import com.example.faithandseas.entity.Artwork;
//import com.example.faithandseas.entity.Artist;
//import com.example.faithandseas.entity.Collection;
//
//public class ArtworkMapper {
//
//    public static ArtworkDTO toDTO(Artwork entity) {
//        if (entity == null) return null;
//
//        ArtworkDTO dto = new ArtworkDTO();
//        dto.setId(entity.getId());
//        dto.setTitle(entity.getTitle());
//        dto.setDescription(entity.getDescription());
//        dto.setImageUrl(entity.getImageUrl());
//        dto.setViewCount(entity.getViewCount());
//
//        // FIX: Gán thông tin Họa sĩ
//        if (entity.getArtist() != null) {
//            dto.setArtistId(entity.getArtist().getId());
//            dto.setArtistName(entity.getArtist().getName());
//            dto.setArtistAvatar(entity.getArtist().getAvatarUrl());
//        }
//
//        // FIX: Gán thông tin Bộ sưu tập
//        if (entity.getCollection() != null) {
//            dto.setCollectionId(entity.getCollection().getId());
//            dto.setCollectionTitle(entity.getCollection().getTitle());
//        }
//
//        // ===== CHỈ THÊM MỚI =====
//        dto.setMaterial(entity.getMaterial());
//        dto.setMedium(entity.getMedium());
//        dto.setWidthCm(entity.getWidthCm());
//        dto.setHeightCm(entity.getHeightCm());
//        dto.setDepthCm(entity.getDepthCm());
//        dto.setYearCreated(entity.getYearCreated());
//        // =======================
//
//        return dto;
//    }
//
//    public static Artwork toEntity(ArtworkDTO dto, Artist artist, Collection collection) {
//        if (dto == null) return null;
//
//        Artwork entity = new Artwork();
//        entity.setId(dto.getId());
//        entity.setTitle(dto.getTitle());
//        entity.setDescription(dto.getDescription());
//        entity.setImageUrl(dto.getImageUrl());
//        entity.setArtist(artist);
//        entity.setCollection(collection);
//        entity.setViewCount(dto.getViewCount());
//
//        // ===== CHỈ THÊM MỚI =====
//        entity.setMaterial(dto.getMaterial());
//        entity.setMedium(dto.getMedium());
//        entity.setWidthCm(dto.getWidthCm());
//        entity.setHeightCm(dto.getHeightCm());
//        entity.setDepthCm(dto.getDepthCm());
//        entity.setYearCreated(dto.getYearCreated());
//        // =======================
//
//        return entity;
//    }
//}
package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Collection;

public class ArtworkMapper {

    // Hàm toDTO giữ nguyên như cũ
    public static ArtworkDTO toDTO(Artwork entity) {
        if (entity == null) return null;
        ArtworkDTO dto = new ArtworkDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setImageUrl(entity.getImageUrl());
        dto.setViewCount(entity.getViewCount());

        if (entity.getArtist() != null) {
            dto.setArtistId(entity.getArtist().getId());
            dto.setArtistName(entity.getArtist().getName());
            dto.setArtistAvatar(entity.getArtist().getAvatarUrl());
        }
        if (entity.getCollection() != null) {
            dto.setCollectionId(entity.getCollection().getId());
            dto.setCollectionTitle(entity.getCollection().getTitle());
        }

        // Map các trường chi tiết
        dto.setMaterial(entity.getMaterial());
        dto.setMedium(entity.getMedium());
        dto.setWidthCm(entity.getWidthCm());
        dto.setHeightCm(entity.getHeightCm());
        dto.setDepthCm(entity.getDepthCm());
        dto.setYearCreated(entity.getYearCreated());
        dto.setHeroDisplayOrder(entity.getHeroDisplayOrder());
        return dto;
    }

    // Hàm toEntity (Dùng cho TẠO MỚI) - Giữ nguyên hoặc sửa nhẹ
    public static Artwork toEntity(ArtworkDTO dto, Artist artist, Collection collection) {
        if (dto == null) return null;
        Artwork entity = new Artwork();
        // Gọi hàm update để tái sử dụng logic gán dữ liệu
        updateEntity(entity, dto, artist, collection);
        return entity;
    }

    // 👇👇👇 THÊM HÀM NÀY ĐỂ SỬA (UPDATE) 👇👇👇
    public static void updateEntity(Artwork entity, ArtworkDTO dto, Artist artist, Collection collection) {
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());

        // Cập nhật quan hệ
        entity.setArtist(artist);
        entity.setCollection(collection);

        // Cập nhật các trường kích thước & thông số
        entity.setMaterial(dto.getMaterial());
        entity.setMedium(dto.getMedium());
        entity.setWidthCm(dto.getWidthCm());
        entity.setHeightCm(dto.getHeightCm());
        entity.setDepthCm(dto.getDepthCm());
        entity.setYearCreated(dto.getYearCreated());
        entity.setHeroDisplayOrder(
                dto.getHeroDisplayOrder() != null ? dto.getHeroDisplayOrder() : 0
        );
    }
}