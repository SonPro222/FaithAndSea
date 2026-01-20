package com.example.faithandseas.service.impl.content;

import com.example.faithandseas.dto.content.HomepageTitle1DTO;
import com.example.faithandseas.entity.content.HomepageTitle1;
import com.example.faithandseas.mapper.content.HomepageTitle1Mapper;
import com.example.faithandseas.repo.content.HomepageTitle1Repository;
import com.example.faithandseas.service.content.HomepageTitle1Service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HomepageTitle1ServiceImpl implements HomepageTitle1Service {

    private final HomepageTitle1Repository repository;

    @Override
    public List<HomepageTitle1DTO> getAllTitles() {
        return repository.findAll().stream()
                .map(HomepageTitle1Mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public HomepageTitle1DTO getTitleById(Long id) {
        HomepageTitle1 entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Title not found with id: " + id));
        return HomepageTitle1Mapper.toDTO(entity);
    }

    @Override
    @Transactional
    public HomepageTitle1DTO createTitle(HomepageTitle1DTO dto) {
        // Chuyển từ DTO -> Entity để lưu vào DB
        HomepageTitle1 entity = HomepageTitle1Mapper.toEntity(dto);
        // ID tự tăng nên set null để an toàn
        entity.setId(null);

        HomepageTitle1 savedEntity = repository.save(entity);
        return HomepageTitle1Mapper.toDTO(savedEntity);
    }

    @Override
    @Transactional
    public HomepageTitle1DTO updateTitle(Long id, HomepageTitle1DTO dto) {
        HomepageTitle1 existingEntity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Title not found with id: " + id));

        // Cập nhật dữ liệu mới
        existingEntity.setMainTitle(dto.getMainTitle());
        existingEntity.setSubTitle(dto.getSubTitle());

        HomepageTitle1 updatedEntity = repository.save(existingEntity);
        return HomepageTitle1Mapper.toDTO(updatedEntity);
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