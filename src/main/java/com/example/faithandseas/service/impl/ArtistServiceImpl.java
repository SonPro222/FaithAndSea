package com.example.faithandseas.service.impl;


import com.example.faithandseas.dto.ArtistDTO;
import com.example.faithandseas.entity.Artist;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.ArtistMapper;
import com.example.faithandseas.repo.ArtistRepository;
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;
    private final UserRepository userRepository;

    @Override
    public List<ArtistDTO> getAllArtists() {
        return artistRepository.findAll().stream()
                .map(ArtistMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ArtistDTO getArtistById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy họa sĩ với ID: " + id));
        return ArtistMapper.toDTO(artist);
    }

    @Override
    @Transactional
    public ArtistDTO createArtist(ArtistDTO dto) {
        User user = null;
        // Kiểm tra nếu có userId thì phải tìm User đó trong DB
        if (dto.getUserId() != null) {
            user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy User với ID: " + dto.getUserId()));

            // (Optional) Kiểm tra xem User này đã là Artist chưa nếu quan hệ 1-1
            // if (artistRepository.existsByUserId(dto.getUserId())) { ... }
        }

        // Map từ DTO sang Entity (sử dụng Mapper bạn cung cấp)
        Artist artist = ArtistMapper.toEntity(dto, user);

        // Lưu xuống DB
        Artist savedArtist = artistRepository.save(artist);

        return ArtistMapper.toDTO(savedArtist);
    }

    @Override
    @Transactional
    public ArtistDTO updateArtist(Long id, ArtistDTO dto) {
        Artist existingArtist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy họa sĩ với ID: " + id));

        // Cập nhật thông tin cơ bản
        existingArtist.setName(dto.getName());
        existingArtist.setBio(dto.getBio());
        existingArtist.setAvatarUrl(dto.getAvatarUrl());

        // Cập nhật User liên kết nếu có thay đổi
        if (dto.getUserId() != null) {
            // Nếu userId khác với userId hiện tại
            if (existingArtist.getUser() == null || !existingArtist.getUser().getId().equals(dto.getUserId())) {
                User newUser = userRepository.findById(dto.getUserId())
                        .orElseThrow(() -> new RuntimeException("User không tồn tại"));
                existingArtist.setUser(newUser);
            }
        } else {
            // Nếu dto.getUserId() null -> Hủy liên kết user (tùy logic nghiệp vụ)
            existingArtist.setUser(null);
        }

        Artist updatedArtist = artistRepository.save(existingArtist);
        return ArtistMapper.toDTO(updatedArtist);
    }

    @Override
    public void deleteArtist(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy họa sĩ để xóa");
        }
        artistRepository.deleteById(id);
    }
}