package com.example.faithandseas.api;

import com.example.faithandseas.dto.ArtistDTO;
import com.example.faithandseas.dto.ArtistProfileDTO;
import com.example.faithandseas.service.ArtWorkService;
import com.example.faithandseas.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtWorkService artWorkService;
    private final ArtistService artistService;
    /**
     * Lấy Profile đầy đủ của họa sĩ
     * Bao gồm: Thông tin cá nhân, danh sách tác phẩm, bài viết (câu chuyện/chặng đường)
     */
    @GetMapping("/{id}/profile")
    public ResponseEntity<ArtistProfileDTO> getArtistProfile(@PathVariable Long id) {
        ArtistProfileDTO profile = artWorkService.getArtistProfile(id);
        return ResponseEntity.ok(profile);
    }
    // 1. Lấy danh sách họa sĩ
    @GetMapping
    public ResponseEntity<List<ArtistDTO>> getAll() {
        return ResponseEntity.ok(artistService.getAllArtists());
    }

    // 2. Lấy chi tiết họa sĩ
    @GetMapping("/{id}")
    public ResponseEntity<ArtistDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.getArtistById(id));
    }

    // 3. Tạo mới họa sĩ
    @PostMapping
    public ResponseEntity<ArtistDTO> create(@RequestBody ArtistDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.createArtist(dto));
    }

    // 4. Cập nhật họa sĩ
    @PutMapping("/{id}")
    public ResponseEntity<ArtistDTO> update(@PathVariable Long id, @RequestBody ArtistDTO dto) {
        return ResponseEntity.ok(artistService.updateArtist(id, dto));
    }

    // 5. Xóa họa sĩ
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}