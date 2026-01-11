package com.example.faithandseas.service;

import com.example.faithandseas.dto.ShareLogDTO;

import java.util.List;
import java.util.Map;

public interface ShareService {
    void recordShare(ShareLogDTO dto);
    long getShareCount(Long artworkId);
    List<ShareLogDTO> getShareDetails(Long artworkId);
    List<Map<String, Object>> getMostSharedArtworksReport(); // Báo cáo cho Admin
}