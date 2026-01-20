package com.example.faithandseas.api.content;

import com.example.faithandseas.dto.content.PosterDTO;
import com.example.faithandseas.service.content.PosterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content/poster") // URL Public
@RequiredArgsConstructor
public class PosterController {

    private final PosterService service;

    // 1. Lấy danh sách Poster (Public)
    @GetMapping
    public ResponseEntity<List<PosterDTO>> getAll() {
        return ResponseEntity.ok(service.getAllPosters());
    }

    // 2. Lấy chi tiết Poster (Public)
    @GetMapping("/{id}")
    public ResponseEntity<PosterDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPosterById(id));
    }
}