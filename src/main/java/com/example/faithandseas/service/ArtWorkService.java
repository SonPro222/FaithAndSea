package com.example.faithandseas.service;

import com.example.faithandseas.dto.ArtistProfileDTO;
import com.example.faithandseas.dto.ArtworkDTO;

import java.util.List;

public interface ArtWorkService {

    List<ArtworkDTO> getAllArtwork();

    ArtworkDTO getArtworkById(Long id);

    ArtworkDTO createArtwork(ArtworkDTO dto);

    ArtworkDTO updateArtwork(Long id, ArtworkDTO dto);

    void deleteArtwork(Long id);

    List<ArtworkDTO> search(String keyword);

    List<ArtworkDTO> getByArtistId(Long artistId);

    List<ArtworkDTO> getByCollectionId(Long collectionId);

    void increaseViewCount(Long artworkId);

    ArtistProfileDTO getArtistProfile(Long artistId);
    List<ArtworkDTO> getLatestByYearCreated();
    List<ArtworkDTO> getArtworksOrderByYearCreatedDesc();
    List<ArtworkDTO> getFeaturedArtworks();
    void updateHeroDisplay(Long id, Integer order);
}
