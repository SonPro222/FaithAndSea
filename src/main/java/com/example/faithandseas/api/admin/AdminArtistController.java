package com.example.faithandseas.api.admin;


import com.example.faithandseas.dto.ArtistDTO;
import com.example.faithandseas.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/artists") // URL riêng cho Admin
@RequiredArgsConstructor
public class AdminArtistController {

    private final ArtistService artistService;

    // 3. Tạo mới họa sĩ (Admin only)
    @PostMapping
    public ResponseEntity<ArtistDTO> create(@RequestBody ArtistDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.createArtist(dto));
    }

    // 4. Cập nhật họa sĩ (Admin only)
    @PutMapping("/{id}")
    public ResponseEntity<ArtistDTO> update(@PathVariable Long id, @RequestBody ArtistDTO dto) {
        return ResponseEntity.ok(artistService.updateArtist(id, dto));
    }

    // 5. Xóa họa sĩ (Admin only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}