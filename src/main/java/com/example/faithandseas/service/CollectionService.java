package com.example.faithandseas.service;

import com.example.faithandseas.dto.CollectionDTO;
import java.util.List;

public interface CollectionService {
    List<CollectionDTO> getAllCollections();

    // Hiển thị chi tiết một bộ sưu tập
    CollectionDTO getCollectionById(Long id);

    // Các hàm CRUD khác
    CollectionDTO createCollection(CollectionDTO dto);
    CollectionDTO updateCollection(Long id, CollectionDTO dto);
    void deleteCollection(Long id);
}