package com.example.faithandseas.api;

import com.example.faithandseas.dto.CollectionDTO;
import com.example.faithandseas.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    // 1. Hiển thị danh sách bộ sưu tập (List)
    @GetMapping
    public ResponseEntity<List<CollectionDTO>> getAll() {
        return ResponseEntity.ok(collectionService.getAllCollections());
    }

    // 2. Hiển thị chi tiết bộ sưu tập (Detail)
    @GetMapping("/{id}")
    public ResponseEntity<CollectionDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(collectionService.getCollectionById(id));
    }

    // 3. Thêm mới
    @PostMapping
    public ResponseEntity<CollectionDTO> create(@RequestBody CollectionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collectionService.createCollection(dto));
    }

    // 4. Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<CollectionDTO> update(@PathVariable Long id, @RequestBody CollectionDTO dto) {
        return ResponseEntity.ok(collectionService.updateCollection(id, dto));
    }

    // 5. Xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        collectionService.deleteCollection(id);
        return ResponseEntity.noContent().build();
    }
}