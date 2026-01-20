package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.PostDTO;
import com.example.faithandseas.entity.*;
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
    private final ArtworkRepository artworkRepository; // Thêm repo này
    private final CollectionRepository collectionRepository; // Thêm repo này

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
        return postRepository.searchPosts(keyword).stream()
                .map(PostMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PostDTO createPost(PostDTO dto) {
        // 1. Tìm Artist
        Artist artist = (dto.getArtistId() != null) ?
                artistRepository.findById(dto.getArtistId()).orElse(null) : null;

        // 2. Tìm User (Creator)
        User creator = userRepository.findById(dto.getCreatedBy())
                .orElseThrow(() -> new RuntimeException("Người tạo không tồn tại"));

        // 3. Tìm Artwork (nếu dto có truyền object artwork và lấy được id)
        Artwork artwork = (dto.getArtwork() != null && dto.getArtwork().getId() != null) ?
                artworkRepository.findById(dto.getArtwork().getId()).orElse(null) : null;

        // 4. Tìm Collection
        Collection collection = (dto.getCollection() != null && dto.getCollection().getId() != null) ?
                collectionRepository.findById(dto.getCollection().getId()).orElse(null) : null;

        // Map sang Entity bằng mapper mới (đã truyền đủ các quan hệ)
        Post post = PostMapper.toEntity(dto, artist, creator, artwork, collection);

        post.setCreatedAt(LocalDateTime.now());
        post.setViewCount(0); // Mặc định 0 lượt xem

        return PostMapper.toDTO(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostDTO updatePost(Long id, PostDTO dto) {
        Post existing = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết để cập nhật"));

        // Cập nhật các trường cơ bản
        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        existing.setStatus(dto.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());
        // Giữ nguyên viewCount hoặc cập nhật từ dto nếu cần

        // Cập nhật quan hệ Artist
        if (dto.getArtistId() != null) {
            Artist artist = artistRepository.findById(dto.getArtistId()).orElse(null);
            existing.setArtist(artist);
        }

        // Cập nhật quan hệ Artwork
        if (dto.getArtwork() != null && dto.getArtwork().getId() != null) {
            Artwork artwork = artworkRepository.findById(dto.getArtwork().getId()).orElse(null);
            existing.setArtwork(artwork);
        } else {
            existing.setArtwork(null); // Hoặc giữ nguyên tùy logic của ông
        }

        // Cập nhật quan hệ Collection
        if (dto.getCollection() != null && dto.getCollection().getId() != null) {
            Collection collection = collectionRepository.findById(dto.getCollection().getId()).orElse(null);
            existing.setCollection(collection);
        } else {
            existing.setCollection(null);
        }

        return PostMapper.toDTO(postRepository.save(existing));
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy bài viết để xóa");
        }
        postRepository.deleteById(id);
    }


    @Override
    public List<PostDTO> getPostsByArtworkId(Long artworkId) {
        return postRepository.findByArtworkId(artworkId).stream()
                .map(PostMapper::toDTO)
                .collect(Collectors.toList());
    }
}