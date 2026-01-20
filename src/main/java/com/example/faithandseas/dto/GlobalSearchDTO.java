package com.example.faithandseas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlobalSearchDTO {
    private Long id;
    private String title;       // Tên hiển thị (Tên họa sĩ, Tên tác phẩm...)
    private String description; // Mô tả phụ (VD: "Họa sĩ", "Bộ sưu tập"...)
    private String image;       // Ảnh đại diện (đã chuẩn hóa)
    private String type;        // Loại: "ARTIST", "COLLECTION", "ARTWORK", "POST"
}