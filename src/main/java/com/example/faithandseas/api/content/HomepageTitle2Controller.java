package com.example.faithandseas.api.content;

import com.example.faithandseas.dto.content.HomepageTitle2DTO;
import com.example.faithandseas.service.content.HomepageTitle2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content/homepage-title-2") // URL Public
@RequiredArgsConstructor
public class HomepageTitle2Controller {

    private final HomepageTitle2Service service;

    // 1. Lấy tất cả danh sách (Frontend hiển thị)
    @GetMapping
    public ResponseEntity<List<HomepageTitle2DTO>> getAll() {
        return ResponseEntity.ok(service.getAllTitles());
    }

    // 2. Lấy chi tiết theo ID
    @GetMapping("/{id}")
    public ResponseEntity<HomepageTitle2DTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTitleById(id));
    }
}