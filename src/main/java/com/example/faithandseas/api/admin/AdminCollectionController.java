package com.example.faithandseas.api.admin;


import com.example.faithandseas.dto.CollectionDTO;
import com.example.faithandseas.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/collections") // URL bảo mật cho Admin
@RequiredArgsConstructor
public class AdminCollectionController {

    private final CollectionService collectionService;

    // 1. Thêm mới bộ sưu tập
    @PostMapping
    public ResponseEntity<CollectionDTO> create(@RequestBody CollectionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collectionService.createCollection(dto));
    }

    // 2. Cập nhật bộ sưu tập
    @PutMapping("/{id}")
    public ResponseEntity<CollectionDTO> update(@PathVariable Long id, @RequestBody CollectionDTO dto) {
        return ResponseEntity.ok(collectionService.updateCollection(id, dto));
    }

    // 3. Xóa bộ sưu tập
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        collectionService.deleteCollection(id);
        return ResponseEntity.noContent().build();
    }
}