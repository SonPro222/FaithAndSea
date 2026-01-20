package com.example.faithandseas.mapper;

import com.example.faithandseas.dto.GlobalSearchDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Collection;
import com.example.faithandseas.entity.Post;

public class SearchMapper {

    // 1. Tác phẩm (Lấy imageUrl của chính nó)
    public static GlobalSearchDTO fromArtwork(Artwork entity) {
        if (entity == null) return null;

        String desc = "Tác phẩm";
        if (entity.getArtist() != null) {
            desc += " • " + entity.getArtist().getName();
        }

        return new GlobalSearchDTO(
                entity.getId(),
                entity.getTitle(),
                desc,
                entity.getImageUrl(), // Ảnh tác phẩm
                "ARTWORK"
        );
    }

    // 2. Bài viết (QUAN TRỌNG: Lấy ảnh từ Tác phẩm liên quan)
    public static GlobalSearchDTO fromPost(Post entity) {
        if (entity == null) return null;

        String image = null;
        // Kiểm tra xem bài viết có gắn với tác phẩm nào không
        if (entity.getArtwork() != null) {
            // Lấy ảnh của tác phẩm để làm ảnh đại diện cho bài viết
            image = entity.getArtwork().getImageUrl();
        }

        return new GlobalSearchDTO(
                entity.getId(),
                entity.getTitle(),
                "Bài viết • Góc nhìn",
                image, // Ảnh lấy từ Artwork
                "POST"
        );
    }

    // 3. Bộ sưu tập (Lấy thumbnailUrl)
    public static GlobalSearchDTO fromCollection(Collection entity) {
        if (entity == null) return null;

        return new GlobalSearchDTO(
                entity.getId(),
                entity.getTitle(),
                "Bộ sưu tập",
                entity.getThumbnailUrl(), // Ảnh thumbnail bộ sưu tập
                "COLLECTION"
        );
    }

    // 4. Họa sĩ (Lấy avatarUrl)
    public static GlobalSearchDTO fromArtist(Artist entity) {
        if (entity == null) return null;

        return new GlobalSearchDTO(
                entity.getId(),
                entity.getName(),
                "Họa sĩ",
                entity.getAvatarUrl(), // Ảnh đại diện họa sĩ
                "ARTIST"
        );
    }
}