package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.ArtistProfileDTO;
import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Collection;
import com.example.faithandseas.entity.Post;
import com.example.faithandseas.mapper.ArtistProfileMapper;
import com.example.faithandseas.mapper.ArtworkMapper;
import com.example.faithandseas.repo.*;
import com.example.faithandseas.service.ArtWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ArtWorkServiceImpl implements ArtWorkService {
    private final PostRepository postRepository;
    private final ArtworkRepository artworkRepository;
    private final ArtistRepository artistRepository;
    private final CollectionRepository collectionRepository;
    private final LikeRepository likeRepository;
    private static final String TARGET_ARTWORK = "ARTWORK";
    @Override
    public List<ArtworkDTO> getAllArtwork() {
        return artworkRepository.findAll()
                .stream()
                .map(artwork -> {
                    ArtworkDTO dto = ArtworkMapper.toDTO(artwork);
                    // 2. Với mỗi artwork, đếm số like và gán vào DTO
                    long count = likeRepository.countByTargetIdAndTargetType(artwork.getId(), TARGET_ARTWORK);
                    dto.setLikeCount((int) count);
                    return dto;
                })
                .toList();
    }

    @Override
    public ArtworkDTO getArtworkById(Long id) {
        Artwork artwork = artworkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artwork not found"));

        ArtworkDTO dto = ArtworkMapper.toDTO(artwork);
        long count = likeRepository.countByTargetIdAndTargetType(id, TARGET_ARTWORK);
        dto.setLikeCount((int) count);

        // 1. Gán tên họa sĩ
        if (artwork.getArtist() != null) {
            dto.setArtistName(artwork.getArtist().getName());
        }

        // 2. Gán tên bộ sưu tập
        if (artwork.getCollection() != null) {
            dto.setCollectionTitle(artwork.getCollection().getTitle());
        }

        // 3. Tìm bài viết liên quan (Dùng PostRepository)
        postRepository.findByArtworkId(id).stream().findFirst().ifPresent(post -> {
            dto.setPostId(post.getId());
        });

        // 4. Giả lập hoặc lấy dữ liệu Like/Comment (Nếu đồng chí chưa có bảng riêng)
        // dto.setLikeCount(interactionService.getLikes(id));

        return dto;
    }

    @Override
    public ArtworkDTO createArtwork(ArtworkDTO dto) {

        Artist artist = artistRepository.findById(dto.getArtistId())
                .orElseThrow(() -> new RuntimeException("Artist not found"));

        Collection collection = null;
        if (dto.getCollectionId() != null) {
            collection = collectionRepository.findById(dto.getCollectionId())
                    .orElseThrow(() -> new RuntimeException("Collection not found"));
        }

        Artwork artwork = ArtworkMapper.toEntity(dto, artist, collection);
        artwork.setViewCount(0);

        return ArtworkMapper.toDTO(artworkRepository.save(artwork));
    }

    @Override
    public ArtworkDTO updateArtwork(Long id, ArtworkDTO dto) {

        Artwork artwork = artworkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artwork not found"));

        Artist artist = artistRepository.findById(dto.getArtistId())
                .orElseThrow(() -> new RuntimeException("Artist not found"));

        Collection collection = null;
        if (dto.getCollectionId() != null) {
            collection = collectionRepository.findById(dto.getCollectionId())
                    .orElseThrow(() -> new RuntimeException("Collection not found"));
        }

        artwork.setTitle(dto.getTitle());
        artwork.setDescription(dto.getDescription());
        artwork.setImageUrl(dto.getImageUrl());
        artwork.setArtist(artist);
        artwork.setCollection(collection);

        return ArtworkMapper.toDTO(artworkRepository.save(artwork));
    }

    @Override
    public void deleteArtwork(Long id) {
        if (!artworkRepository.existsById(id)) {
            throw new RuntimeException("Artwork not found");
        }
        artworkRepository.deleteById(id);
    }

    @Override
    public List<ArtworkDTO> search(String keyword) {
        return artworkRepository.search(keyword)
                .stream()
                .map(ArtworkMapper::toDTO)
                .toList();
    }

    @Override
    public List<ArtworkDTO> getByArtistId(Long artistId) {
        return artworkRepository.findByArtistId(artistId)
                .stream()
                .map(ArtworkMapper::toDTO)
                .toList();
    }

    @Override
    public List<ArtworkDTO> getByCollectionId(Long collectionId) {
        return artworkRepository.findByCollectionId(collectionId)
                .stream()
                .map(ArtworkMapper::toDTO)
                .toList();
    }

    @Override
    public void increaseViewCount(Long artworkId) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new RuntimeException("Artwork not found"));
        artwork.setViewCount(artwork.getViewCount() + 1);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtistProfileDTO getArtistProfile(Long artistId) {
        Artist artist = artistRepository.findById(artistId)
                .orElseThrow(() -> new RuntimeException("Artist not found"));

        List<Artwork> artworks = artworkRepository.findByArtistId(artistId);
        List<Post> posts = postRepository.findByArtistId(artistId);

        // Tính số lượng bộ sưu tập độc nhất mà họa sĩ này có tác phẩm tham gia
        long collectionCount = artworks.stream()
                .map(Artwork::getCollection)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .count();

        ArtistProfileDTO profile = ArtistProfileMapper.toDTO(artist, artworks, posts);
        profile.setTotalCollections((int) collectionCount); // Gán vào DTO

        return profile;
    }
}


