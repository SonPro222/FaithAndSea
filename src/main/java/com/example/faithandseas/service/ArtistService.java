package com.example.faithandseas.service;

import com.example.faithandseas.dto.ArtistDTO;

import java.util.List;

public interface ArtistService {
    List<ArtistDTO> getAllArtists();
    ArtistDTO getArtistById(Long id);
    ArtistDTO createArtist(ArtistDTO dto);
    ArtistDTO updateArtist(Long id, ArtistDTO dto);
    void deleteArtist(Long id);
}