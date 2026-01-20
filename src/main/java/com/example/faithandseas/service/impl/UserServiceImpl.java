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
import java.util.Optional;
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
    @Override
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        return mapToDTO(user);
    }

    // --- HÀM 2: Xử lý Login Google ---
    @Override
    public void processOAuthPostLogin(String email, String name, String avatarUrl) {
        Optional<User> existUser = userRepository.findByEmail(email);

        if (existUser.isPresent()) {
            // TRƯỜNG HỢP 1: User cũ -> Cập nhật thông tin mới nhất từ Google
            User user = existUser.get();
            boolean isUpdated = false;

            // Nếu avatar trên Google thay đổi thì cập nhật vào DB
            if (avatarUrl != null && !avatarUrl.equals(user.getAvatarUrl())) {
                user.setAvatarUrl(avatarUrl);
                isUpdated = true;
            }
            // Nếu tên thay đổi (hiếm)
            if (name != null && !name.equals(user.getFullName())) {
                user.setFullName(name);
                isUpdated = true;
            }

            if (isUpdated) {
                userRepository.save(user);
            }
        } else {
            // TRƯỜNG HỢP 2: User mới -> Tạo mới trong DB
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFullName(name);
            newUser.setAvatarUrl(avatarUrl);
            newUser.setProvider("GOOGLE");
            newUser.setRole("USER");   // Mặc định là User thường
            newUser.setStatus("ACTIVE"); // Mặc định là hoạt động

            userRepository.save(newUser);
        }
    }

    // Hàm phụ: Map từ Entity sang DTO
    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setProvider(user.getProvider());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}