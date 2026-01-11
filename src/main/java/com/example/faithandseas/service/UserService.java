package com.example.faithandseas.service;

import com.example.faithandseas.dto.UserDTO;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO toggleUserStatus(Long userId); // Khóa hoặc mở khóa
    UserDTO promoteToArtist(Long userId);  // Cấp quyền Artist
    UserDTO demoteToUser(Long userId);    // Thu hồi quyền Artist
}