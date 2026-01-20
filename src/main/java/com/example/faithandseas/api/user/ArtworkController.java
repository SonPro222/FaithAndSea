package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.service.ArtWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artworks") // URL Public cho khách
@RequiredArgsConstructor
public class ArtworkController {

    private final ArtWorkService artWorkService;

    // 1. Lấy tất cả tranh
    @GetMapping
    public ResponseEntity<List<ArtworkDTO>> getAll() {
        return ResponseEntity.ok(artWorkService.getAllArtwork());
    }

    // 2. Xem chi tiết tranh
    @GetMapping("/{id}")
    public ResponseEntity<ArtworkDTO> getById(@PathVariable Long id) {
        // artWorkService.increaseViewCount(id); // Logic tăng view để ở service là đẹp nhất
        return ResponseEntity.ok(artWorkService.getArtworkById(id));
    }

    // 3. Tìm kiếm tranh
    @GetMapping("/search")
    public ResponseEntity<List<ArtworkDTO>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(artWorkService.search(keyword));
    }

    // 4. Lấy tranh theo Họa sĩ
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<List<ArtworkDTO>> byArtist(@PathVariable Long artistId) {
        return ResponseEntity.ok(artWorkService.getByArtistId(artistId));
    }

    // 5. Lấy tranh theo Bộ sưu tập
    @GetMapping("/collection/{collectionId}")
    public ResponseEntity<List<ArtworkDTO>> byCollection(@PathVariable Long collectionId) {
        return ResponseEntity.ok(artWorkService.getByCollectionId(collectionId));
    }

    // 6. Lấy tranh mới nhất theo năm sáng tác (để làm slide hoặc highlight)
    @GetMapping("/latest-by-year")
    public ResponseEntity<List<ArtworkDTO>> latestByYearCreated() {
        return ResponseEntity.ok(artWorkService.getLatestByYearCreated());
    }

    // 7. Lấy danh sách tranh sắp xếp theo năm giảm dần
    @GetMapping("/by-year")
    public ResponseEntity<List<ArtworkDTO>> artworksByYearDesc() {
        return ResponseEntity.ok(artWorkService.getArtworksOrderByYearCreatedDesc());
    }
    // 8. Lấy danh sách tranh để hiển thị lên Hero Slide (có heroDisplayOrder > 0)
    @GetMapping("/featured")
    public ResponseEntity<List<ArtworkDTO>> getFeaturedArtworks() {
        return ResponseEntity.ok(artWorkService.getFeaturedArtworks());
    }
}