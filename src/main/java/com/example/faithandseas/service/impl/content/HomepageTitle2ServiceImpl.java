package com.example.faithandseas.service.impl.content;

import com.example.faithandseas.dto.content.HomepageTitle2DTO;
import com.example.faithandseas.entity.content.HomepageTitle2;
import com.example.faithandseas.mapper.content.HomepageTitle2Mapper;
import com.example.faithandseas.repo.content.HomepageTitle2Repository;
import com.example.faithandseas.service.content.HomepageTitle2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HomepageTitle2ServiceImpl implements HomepageTitle2Service {

    private final HomepageTitle2Repository repository;

    @Override
    public List<HomepageTitle2DTO> getAllTitles() {
        return repository.findAll().stream()
                .map(HomepageTitle2Mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public HomepageTitle2DTO getTitleById(Long id) {
        HomepageTitle2 entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Title not found with id: " + id));
        return HomepageTitle2Mapper.toDTO(entity);
    }

    @Override
    @Transactional
    public HomepageTitle2DTO createTitle(HomepageTitle2DTO dto) {
        // Chuyển từ DTO -> Entity để lưu vào DB
        HomepageTitle2 entity = HomepageTitle2Mapper.toEntity(dto);
        // ID tự tăng nên set null để an toàn
        entity.setId(null);

        HomepageTitle2 savedEntity = repository.save(entity);
        return HomepageTitle2Mapper.toDTO(savedEntity);
    }

    @Override
    @Transactional
    public HomepageTitle2DTO updateTitle(Long id, HomepageTitle2DTO dto) {
        HomepageTitle2 existingEntity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Title not found with id: " + id));

        // Cập nhật dữ liệu mới
        existingEntity.setMainTitle(dto.getMainTitle());
        existingEntity.setSubTitle(dto.getSubTitle());

        HomepageTitle2 updatedEntity = repository.save(existingEntity);
        return HomepageTitle2Mapper.toDTO(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteTitle(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Title not found with id: " + id);
        }
        repository.deleteById(id);
    }
}