package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.ShareLogDTO;
import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.ShareLog;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.ShareLogMapper;
import com.example.faithandseas.repo.ArtworkRepository;
import com.example.faithandseas.repo.ShareLogRepository;
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShareServiceImpl implements ShareService {

    private final ShareLogRepository shareLogRepository;
    private final UserRepository userRepository;
    private final ArtworkRepository artworkRepository;

    private static final String TYPE_ARTWORK = "ARTWORK";

    @Override
    @Transactional
    public void recordShare(ShareLogDTO dto) {
        // Kiểm tra user nếu có (user_id có thể null nếu cho phép khách share)
        User user = null;
        if (dto.getUserId() != null) {
            user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Chặn user bị khóa
            if ("BLOCKED".equals(user.getStatus())) {
                throw new RuntimeException("Tài khoản bị khóa, không thể thực hiện");
            }
        }

        ShareLog entity = ShareLogMapper.toEntity(dto, user);
        entity.setSharedAt(LocalDateTime.now());
        shareLogRepository.save(entity);
    }

    @Override
    public long getShareCount(Long artworkId) {
        return shareLogRepository.countByTargetIdAndTargetType(artworkId, TYPE_ARTWORK);
    }

    @Override
    public List<ShareLogDTO> getShareDetails(Long artworkId) {
        return shareLogRepository.findAllByTargetIdAndTargetTypeOrderBySharedAtDesc(artworkId, TYPE_ARTWORK)
                .stream()
                .map(ShareLogMapper::toDTO)
                .toList();
    }

    @Override
    public List<Map<String, Object>> getMostSharedArtworksReport() {
        List<Object[]> results = shareLogRepository.findTopSharedArtworks();
        return results.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            Long artworkId = (Long) row[0];
            Long count = (Long) row[1];

            // Lấy thêm tên tác phẩm để báo cáo dễ đọc
            String title = artworkRepository.findById(artworkId)
                    .map(Artwork::getTitle).orElse("Unknown");

            map.put("artworkId", artworkId);
            map.put("title", title);
            map.put("shareCount", count);
            return map;
        }).toList();
    }
}