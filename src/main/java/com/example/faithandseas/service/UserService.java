package com.example.faithandseas.service;

import com.example.faithandseas.dto.UserDTO;

import java.util.List;

public interface UserService {
    void processOAuthPostLogin(String email, String name, String avatarUrl);
    UserDTO getUserByEmail(String email);
    List<UserDTO> getAllUsers();
    UserDTO toggleUserStatus(Long userId); // Khóa hoặc mở khóa
    UserDTO promoteToArtist(Long userId);  // Cấp quyền Artist
    UserDTO demoteToUser(Long userId);    // Thu hồi quyền Artist
}