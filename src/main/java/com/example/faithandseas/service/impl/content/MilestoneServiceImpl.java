package com.example.faithandseas.service.impl.content;


import com.example.faithandseas.dto.content.MilestoneDTO;
import com.example.faithandseas.entity.content.Milestone;
import com.example.faithandseas.mapper.content.MilestoneMapper; // Import Mapper mới
import com.example.faithandseas.repo.content.MilestoneRepository;
import com.example.faithandseas.service.content.MilestoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MilestoneServiceImpl implements MilestoneService {

    private final MilestoneRepository repository;

    @Override
    public List<MilestoneDTO> getAllMilestones() {
        return repository.findAllByOrderByEventYearAsc()
                .stream()
                .map(MilestoneMapper::toDTO) // Gọi Mapper ở đây
                .collect(Collectors.toList());
    }

    @Override
    public MilestoneDTO createMilestone(MilestoneDTO dto) {
        // Gọi Mapper chuyển DTO thành Entity để lưu
        Milestone entity = MilestoneMapper.toEntity(dto);
        entity.setId(null);
        // Lưu xong thì map ngược lại thành DTO để trả về
        return MilestoneMapper.toDTO(repository.save(entity));
    }

    @Override
    public MilestoneDTO updateMilestone(Long id, MilestoneDTO dto) {
        Milestone entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Milestone ID: " + id));

        // Cập nhật dữ liệu từ DTO vào Entity cũ
        entity.setEventYear(dto.getEventYear());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());

        return MilestoneMapper.toDTO(repository.save(entity));
    }

    @Override
    public void deleteMilestone(Long id) {
        repository.deleteById(id);
    }
}