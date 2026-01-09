package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.CollectionDTO;
import com.example.faithandseas.entity.Collection;
import com.example.faithandseas.mapper.CollectionMapper;
import com.example.faithandseas.repo.CollectionRepository;
import com.example.faithandseas.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionRepository collectionRepository;

    @Override
    public List<CollectionDTO> getAllCollections() {
        return collectionRepository.findAll()
                .stream()
                .map(CollectionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CollectionDTO getCollectionById(Long id) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ sưu tập với ID: " + id));
        return CollectionMapper.toDTO(collection);
    }


    @Override
    public CollectionDTO createCollection(CollectionDTO dto) {
        Collection entity = CollectionMapper.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now()); // Gán ngày tạo mới
        Collection saved = collectionRepository.save(entity);
        return CollectionMapper.toDTO(saved);
    }

    @Override
    public CollectionDTO updateCollection(Long id, CollectionDTO dto) {
        Collection existing = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy để cập nhật"));

        // Cập nhật thông tin từ DTO vào Entity
        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setThumbnailUrl(dto.getThumbnailUrl());

        Collection updated = collectionRepository.save(existing);
        return CollectionMapper.toDTO(updated);
    }

    @Override
    public void deleteCollection(Long id) {
        if (!collectionRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy để xóa");
        }
        collectionRepository.deleteById(id);
    }
}
