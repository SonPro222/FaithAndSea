package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Like;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.ArtworkMapper;
import com.example.faithandseas.mapper.UserMapper;
import com.example.faithandseas.repo.ArtworkRepository;
import com.example.faithandseas.repo.LikeRepository;
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final ArtworkRepository artworkRepository;

    private static final String TARGET_ARTWORK = "ARTWORK";

    @Override
    @Transactional
    public void toggleLike(Long userId, Long artworkId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // KIỂM TRA BLOCK: Nếu user bị khóa thì không cho like
        if ("BLOCKED".equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản của bạn đang bị khóa, không thể thực hiện thao tác này.");
        }

        if (likeRepository.existsByUserIdAndTargetIdAndTargetType(userId, artworkId, TARGET_ARTWORK)) {
            // Nếu đã like rồi thì xóa (Unlike)
            likeRepository.deleteByUserIdAndTargetIdAndTargetType(userId, artworkId, TARGET_ARTWORK);
        } else {
            // Nếu chưa like thì tạo mới
            Like like = new Like();
            like.setUser(user);
            like.setTargetId(artworkId);
            like.setTargetType(TARGET_ARTWORK);
            like.setCreatedAt(LocalDateTime.now());
            likeRepository.save(like);
        }
    }

    @Override
    public long getLikeCount(Long artworkId) {
        return likeRepository.countByTargetIdAndTargetType(artworkId, TARGET_ARTWORK);
    }

    @Override
    public List<UserDTO> getUsersWhoLiked(Long artworkId) {
        List<Like> likes = likeRepository.findAllByTargetIdAndTargetType(artworkId, TARGET_ARTWORK);
        return likes.stream()
                .map(like -> UserMapper.toDTO(like.getUser()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ArtworkDTO> getLikedArtworksByUserId(Long userId) {
        // 1. Tìm tất cả lượt like của user này với targetType là "ARTWORK"
        // (Để tránh lấy nhầm like của Post hay Comment)
        List<Like> likes = likeRepository.findByUserIdAndTargetType(userId, "ARTWORK");

        if (likes.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. Lấy ra danh sách ID của các bức tranh
        List<Long> artworkIds = likes.stream()
                .map(Like::getTargetId)
                .collect(Collectors.toList());

        // 3. Truy vấn bảng Artwork để lấy thông tin chi tiết (Title, Image, Artist...)
        List<Artwork> artworks = artworkRepository.findAllById(artworkIds);

        // 4. Dùng ArtworkMapper của anh để chuyển sang DTO
        return artworks.stream()
                .map(ArtworkMapper::toDTO) // Gọi hàm static toDTO anh đã viết
                .collect(Collectors.toList());
    }
}