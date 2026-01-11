package com.example.faithandseas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistProfileDTO {
    private ArtistDTO artistInfo;        // Thông tin cơ bản từ bảng artists
    private List<ArtworkDTO> artworks;   // Danh sách tranh từ bảng artworks
    private List<PostDTO> stories;       // Bài viết/Câu chuyện từ bảng posts
    private int totalArtworks;
    private Integer totalCollections;// Số lượng tác phẩm (để hiển thị con số thống kê)
}