package com.example.faithandseas.api;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.service.ArtWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artworks")
@RequiredArgsConstructor
public class ArtworkController {

    private final ArtWorkService artWorkService;

    @GetMapping
    public List<ArtworkDTO> getAll() {
        return artWorkService.getAllArtwork();
    }

    @GetMapping("/{id}")
    public ArtworkDTO getById(@PathVariable Long id) {
        artWorkService.increaseViewCount(id);
        return artWorkService.getArtworkById(id);
    }

    @PostMapping
    public ArtworkDTO create(@RequestBody ArtworkDTO dto) {
        return artWorkService.createArtwork(dto);
    }

    @PutMapping("/{id}")
    public ArtworkDTO update(@PathVariable Long id,
                             @RequestBody ArtworkDTO dto) {
        return artWorkService.updateArtwork(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        artWorkService.deleteArtwork(id);
    }

    @GetMapping("/search")
    public List<ArtworkDTO> search(@RequestParam String keyword) {
        return artWorkService.search(keyword);
    }

    @GetMapping("/artist/{artistId}")
    public List<ArtworkDTO> byArtist(@PathVariable Long artistId) {
        return artWorkService.getByArtistId(artistId);
    }

    @GetMapping("/collection/{collectionId}")
    public List<ArtworkDTO> byCollection(@PathVariable Long collectionId) {
        return artWorkService.getByCollectionId(collectionId);
    }
}
