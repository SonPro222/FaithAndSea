package com.example.faithandseas.service.impl;


import com.example.faithandseas.dto.PostDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Post;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.PostMapper;
import com.example.faithandseas.repo.*;
import com.example.faithandseas.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final ArtistRepository artistRepository;
    private final UserRepository userRepository;

    @Override
    public List<PostDTO> getAllPosts() {
        return postRepository.findAll().stream()
                .map(PostMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostDTO getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết id: " + id));
        return PostMapper.toDTO(post);
    }

    @Override
    public List<PostDTO> search(String keyword) {
        // Gọi hàm search phức hợp đã viết ở Repository
        return postRepository.searchPosts(keyword).stream()
                .map(PostMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PostDTO createPost(PostDTO dto) {
        // Tìm Artist và User (người tạo) từ ID trong DTO
        Artist artist = (dto.getArtistId() != null) ?
                artistRepository.findById(dto.getArtistId()).orElse(null) : null;

        User creator = userRepository.findById(dto.getCreatedBy())
                .orElseThrow(() -> new RuntimeException("Người tạo không tồn tại"));

        Post post = PostMapper.toEntity(dto, artist, creator);
        post.setCreatedAt(LocalDateTime.now());
        post.setViewCount(0); // Mặc định 0 lượt xem

        return PostMapper.toDTO(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostDTO updatePost(Long id, PostDTO dto) {
        Post existing = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết để cập nhật"));

        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        existing.setThumbnailUrl(dto.getThumbnailUrl());
        existing.setStatus(dto.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());

        // Cập nhật lại họa sĩ nếu có thay đổi
        if (dto.getArtistId() != null) {
            Artist artist = artistRepository.findById(dto.getArtistId()).orElse(null);
            existing.setArtist(artist);
        }

        return PostMapper.toDTO(postRepository.save(existing));
    }

    @Override
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }
}