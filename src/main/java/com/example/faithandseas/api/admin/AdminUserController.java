package com.example.faithandseas.api.admin;

import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    // 1. Xem danh sách user
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // 2. Khóa / Mở khóa user
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<UserDTO> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(userService.toggleUserStatus(id));
    }

    // 3. Cấp quyền ARTIST
    @PatchMapping("/{id}/promote")
    public ResponseEntity<UserDTO> promoteToArtist(@PathVariable Long id) {
        return ResponseEntity.ok(userService.promoteToArtist(id));
    }

    // 4. Thu hồi quyền ARTIST
    @PatchMapping("/{id}/demote")
    public ResponseEntity<UserDTO> demoteToUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.demoteToUser(id));
    }

}