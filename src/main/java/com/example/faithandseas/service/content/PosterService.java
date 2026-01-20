package com.example.faithandseas.service.content;

import com.example.faithandseas.dto.content.PosterDTO;
import java.util.List;

public interface PosterService {
    List<PosterDTO> getAllPosters();
    PosterDTO getPosterById(Long id);
    PosterDTO createPoster(PosterDTO dto);
    PosterDTO updatePoster(Long id, PosterDTO dto);
    void deletePoster(Long id);
}