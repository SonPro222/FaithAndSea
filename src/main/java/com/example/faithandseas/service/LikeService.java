package com.example.faithandseas.service;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.dto.UserDTO;

import java.util.List;

public interface LikeService {
    void toggleLike(Long userId, Long artworkId); // Like nếu chưa like, Unlike nếu rồi
    long getLikeCount(Long artworkId);
    List<UserDTO> getUsersWhoLiked(Long artworkId);  // Danh sách người đã like

    // Thêm hàm này vào Interface
    List<ArtworkDTO> getLikedArtworksByUserId(Long userId);
}