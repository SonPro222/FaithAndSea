package com.example.faithandseas.api.admin;


import com.example.faithandseas.dto.content.HomepageTitle1DTO;
import com.example.faithandseas.service.content.HomepageTitle1Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/content/homepage-title-1") // URL Admin
@RequiredArgsConstructor
public class AdminHomepageTitle1Controller {

    private final HomepageTitle1Service service;

    // Em thấy trong code cũ anh thiếu hàm Create (POST),
    // nếu có thì anh thêm vào đây nhé.

    // 4. Cập nhật nội dung (Admin thay đổi text, ảnh...)
    @PutMapping("/{id}")
    public ResponseEntity<HomepageTitle1DTO> update(@PathVariable Long id, @RequestBody HomepageTitle1DTO dto) {
        return ResponseEntity.ok(service.updateTitle(id, dto));
    }

    // 5. Xóa nội dung
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTitle(id);
        return ResponseEntity.noContent().build();
    }
}