package com.example.faithandseas.api.content;

import com.example.faithandseas.dto.content.HomepageTitle1DTO;
import com.example.faithandseas.service.content.HomepageTitle1Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content/homepage-title-1") // URL Public
@RequiredArgsConstructor
public class HomepageTitle1Controller {

    private final HomepageTitle1Service service;

    // 1. Lấy tất cả danh sách (Frontend gọi để hiển thị lên Home)
    @GetMapping
    public ResponseEntity<List<HomepageTitle1DTO>> getAll() {
        return ResponseEntity.ok(service.getAllTitles());
    }

    // 2. Lấy chi tiết theo ID
    @GetMapping("/{id}")
    public ResponseEntity<HomepageTitle1DTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTitleById(id));
    }
}