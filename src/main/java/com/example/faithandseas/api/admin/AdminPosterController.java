package com.example.faithandseas.api.admin;

import com.example.faithandseas.dto.content.PosterDTO;
import com.example.faithandseas.service.content.PosterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/content/poster") // URL Admin
@RequiredArgsConstructor
public class AdminPosterController {

    private final PosterService service;

    // Em thấy code cũ thiếu hàm POST (Tạo mới), nếu có anh thêm vào đây nhé.

    // 3. Cập nhật Poster (Admin only)
    @PutMapping("/{id}")
    public ResponseEntity<PosterDTO> update(@PathVariable Long id, @RequestBody PosterDTO dto) {
        return ResponseEntity.ok(service.updatePoster(id, dto));
    }

    // 4. Xóa Poster (Admin only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deletePoster(id);
        return ResponseEntity.noContent().build();
    }
}