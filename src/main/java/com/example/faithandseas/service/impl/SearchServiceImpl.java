package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.GlobalSearchDTO;
import com.example.faithandseas.mapper.SearchMapper;
import com.example.faithandseas.repo.ArtistRepository;
import com.example.faithandseas.repo.ArtworkRepository;
import com.example.faithandseas.repo.CollectionRepository;
import com.example.faithandseas.repo.PostRepository;
import com.example.faithandseas.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final ArtistRepository artistRepository;
    private final CollectionRepository collectionRepository;
    private final ArtworkRepository artworkRepository;
    private final PostRepository postRepository;

    @Override
    public List<GlobalSearchDTO> searchAll(String keyword) {
        List<GlobalSearchDTO> results = new ArrayList<>();

        // Nếu từ khóa rỗng hoặc null thì trả về list rỗng ngay
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String searchKey = keyword.trim();

        // 1. Tìm HỌA SĨ (theo tên)
        // mapper: Artist -> GlobalSearchDTO
        results.addAll(artistRepository.findByNameContainingIgnoreCase(searchKey)
                .stream()
                .map(SearchMapper::fromArtist)
                .toList());

        // 2. Tìm BỘ SƯU TẬP (theo tiêu đề)
        // mapper: Collection -> GlobalSearchDTO
        results.addAll(collectionRepository.findByTitleContainingIgnoreCase(searchKey)
                .stream()
                .map(SearchMapper::fromCollection)
                .toList());

        // 3. Tìm TÁC PHẨM (theo tiêu đề)
        // mapper: Artwork -> GlobalSearchDTO
        results.addAll(artworkRepository.findByTitleContainingIgnoreCase(searchKey)
                .stream()
                .map(SearchMapper::fromArtwork)
                .toList());

        // 4. Tìm BÀI VIẾT (theo tiêu đề)
        // mapper: Post -> GlobalSearchDTO (đã fix lấy ảnh từ Artwork)
        results.addAll(postRepository.findByTitleContainingIgnoreCase(searchKey)
                .stream()
                .map(SearchMapper::fromPost)
                .toList());

        return results;
    }
}