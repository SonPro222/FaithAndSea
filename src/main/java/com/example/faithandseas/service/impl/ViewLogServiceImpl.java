package com.example.faithandseas.service.impl;

import com.example.faithandseas.entity.ViewLog;
import com.example.faithandseas.repo.ArtworkRepository;
import com.example.faithandseas.repo.ViewLogRepository;
import com.example.faithandseas.service.ViewLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ViewLogServiceImpl implements ViewLogService {

    private final ViewLogRepository viewLogRepository;
    private final ArtworkRepository artworkRepository;

    private static final String TYPE_ARTWORK = "ARTWORK";

    // Ghi nhận lượt xem mới và cập nhật counter trong bảng Artwork
    @Override
    @Transactional
    public void recordView(Long targetId, String targetType, String ipAddress) {
        // 1. Lưu vào log
        ViewLog log = new ViewLog();
        log.setTargetId(targetId);
        log.setTargetType(targetType);
        log.setIpAddress(ipAddress);
        log.setViewedAt(LocalDateTime.now());
        viewLogRepository.save(log);

        // 2. Nếu là Artwork, tăng biến viewCount trong bảng Artworks (để load nhanh)
        if (TYPE_ARTWORK.equals(targetType)) {
            artworkRepository.findById(targetId).ifPresent(artwork -> {
                artwork.setViewCount(artwork.getViewCount() + 1);
                artworkRepository.save(artwork);
            });
        }
    }

    @Override
    public long getTotalArtworksViews() {

        return artworkRepository.getTotalSystemViews();
    }
    @Override
    public long getViewsByArtwork(Long artworkId) {
        return artworkRepository.findById(artworkId)
                .map(artwork -> (long) artwork.getViewCount())
                .orElse(0L);
    }
    @Override
    public long getViewsByCollection(Long collectionId) {
        return viewLogRepository.countViewsByCollectionId(collectionId);
    }
}