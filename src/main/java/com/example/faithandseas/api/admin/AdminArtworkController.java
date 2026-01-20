package com.example.faithandseas.api.admin;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.service.ArtWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/artworks") // URL riêng cho Admin
@RequiredArgsConstructor
public class AdminArtworkController {

    private final ArtWorkService artWorkService;

    // 1. Thêm tranh mới
    @PostMapping
    public ResponseEntity<ArtworkDTO> create(@RequestBody ArtworkDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artWorkService.createArtwork(dto));
    }

    // 2. Sửa thông tin tranh
    @PutMapping("/{id}")
    public ResponseEntity<ArtworkDTO> update(@PathVariable Long id, @RequestBody ArtworkDTO dto) {
        return ResponseEntity.ok(artWorkService.updateArtwork(id, dto));
    }

    // 3. Xóa tranh
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        artWorkService.deleteArtwork(id);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{id}/hero-display")
    public ResponseEntity<Void> updateHeroDisplay(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Integer order
    ) {
        artWorkService.updateHeroDisplay(id, order);
        return ResponseEntity.ok().build();
    }
}