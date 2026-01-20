package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.ArtistDTO;
import com.example.faithandseas.dto.ArtistProfileDTO;
import com.example.faithandseas.service.ArtWorkService;
import com.example.faithandseas.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists") // URL Public
@RequiredArgsConstructor
public class ArtistController {

    private final ArtWorkService artWorkService;
    private final ArtistService artistService;

    // 1. Lấy danh sách họa sĩ (Public)
    @GetMapping
    public ResponseEntity<List<ArtistDTO>> getAll() {
        return ResponseEntity.ok(artistService.getAllArtists());
    }

    // 2. Lấy chi tiết họa sĩ (Public)
    @GetMapping("/{id}")
    public ResponseEntity<ArtistDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.getArtistById(id));
    }

    /**
     * Lấy Profile đầy đủ của họa sĩ (Public)
     */
    @GetMapping("/{id}/profile")
    public ResponseEntity<ArtistProfileDTO> getArtistProfile(@PathVariable Long id) {
        ArtistProfileDTO profile = artWorkService.getArtistProfile(id);
        return ResponseEntity.ok(profile);
    }
}