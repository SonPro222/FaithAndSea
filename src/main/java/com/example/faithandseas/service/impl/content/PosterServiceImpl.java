package com.example.faithandseas.service.impl.content;

import com.example.faithandseas.dto.content.PosterDTO;
import com.example.faithandseas.entity.content.Poster;
import com.example.faithandseas.mapper.content.PosterMapper;
import com.example.faithandseas.repo.content.PosterRepository;
import com.example.faithandseas.service.content.PosterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PosterServiceImpl implements PosterService {

    private final PosterRepository repository;

    @Override
    public List<PosterDTO> getAllPosters() {
        return repository.findAll().stream()
                .map(PosterMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PosterDTO getPosterById(Long id) {
        Poster entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poster not found with id: " + id));
        return PosterMapper.toDTO(entity);
    }

    @Override
    @Transactional
    public PosterDTO createPoster(PosterDTO dto) {
        Poster entity = PosterMapper.toEntity(dto);
        entity.setId(null);

        // Nếu không gửi màu lên thì gán mặc định để tránh null
        if(entity.getTextColor() == null) entity.setTextColor("#FFFFFF");
        if(entity.getContentPosition() == null) entity.setContentPosition("left");

        return PosterMapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public PosterDTO updatePoster(Long id, PosterDTO dto) {
        Poster existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poster not found with id: " + id));

        // Update từng trường
        existing.setMainTitle(dto.getMainTitle());
        existing.setSubTitle(dto.getSubTitle());
        existing.setContent(dto.getContent());
        existing.setArtistName(dto.getArtistName());
        existing.setLocation(dto.getLocation());
        existing.setEventTime(dto.getEventTime());
        existing.setImageUrl(dto.getImageUrl());
        existing.setTextColor(dto.getTextColor());
        existing.setContentPosition(dto.getContentPosition());

        return PosterMapper.toDTO(repository.save(existing));
    }

    @Override
    @Transactional
    public void deletePoster(Long id) {
        if (!repository.existsById(id)) throw new RuntimeException("Not found id: " + id);
        repository.deleteById(id);
    }
}