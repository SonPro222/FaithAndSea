package com.example.faithandseas.service;
public interface ViewLogService {
    void recordView(Long targetId, String targetType, String ipAddress);
    long getTotalArtworksViews();
    long getViewsByArtwork(Long artworkId);
    long getViewsByCollection(Long collectionId);
}