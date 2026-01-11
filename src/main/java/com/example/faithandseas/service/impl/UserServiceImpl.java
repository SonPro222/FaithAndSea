package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.UserMapper;
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    // Giả sử bạn có ArtistRepository để quản lý bảng artists
    // private final ArtistRepository artistRepository;

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserDTO toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Đảo trạng thái
        String newStatus = user.getStatus().equals("ACTIVE") ? "BLOCKED" : "ACTIVE";
        user.setStatus(newStatus);

        return UserMapper.toDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserDTO promoteToArtist(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole("ARTIST");

        // Logic tạo record bên bảng Artists nếu cần
        // Artist artist = new Artist();
        // artist.setUser(user);
        // artistRepository.save(artist);

        return UserMapper.toDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserDTO demoteToUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole("USER");

        // Logic set artist.is_active = false ở đây nếu cần

        return UserMapper.toDTO(userRepository.save(user));
    }
}