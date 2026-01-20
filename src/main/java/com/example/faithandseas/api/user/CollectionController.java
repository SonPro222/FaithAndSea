package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.CollectionDTO;
import com.example.faithandseas.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections") // URL Public
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    // 1. Hiển thị danh sách bộ sưu tập
    @GetMapping
    public ResponseEntity<List<CollectionDTO>> getAll() {
        return ResponseEntity.ok(collectionService.getAllCollections());
    }

    // 2. Hiển thị chi tiết bộ sưu tập
    @GetMapping("/{id}")
    public ResponseEntity<CollectionDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(collectionService.getCollectionById(id));
    }
}