package com.example.faithandseas.api.admin;


import com.example.faithandseas.dto.content.HomepageTitle2DTO;
import com.example.faithandseas.service.content.HomepageTitle2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/content/homepage-title-2") // URL Admin
@RequiredArgsConstructor
public class AdminHomepageTitle2Controller {

    private final HomepageTitle2Service service;

    // 3. Cập nhật nội dung
    @PutMapping("/{id}")
    public ResponseEntity<HomepageTitle2DTO> update(@PathVariable Long id, @RequestBody HomepageTitle2DTO dto) {
        return ResponseEntity.ok(service.updateTitle(id, dto));
    }

    // 4. Xóa nội dung
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTitle(id);
        return ResponseEntity.noContent().build();
    }
}