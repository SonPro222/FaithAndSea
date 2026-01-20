package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // API này VueJS sẽ gọi mỗi khi F5 trang web
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Chưa đăng nhập");
        }

        // Lấy email từ Session hiện tại
        String email = principal.getAttribute("email");

        // Tìm user trong DB để trả về ID, Role, Avatar...
        UserDTO userDTO = userService.getUserByEmail(email);
        return ResponseEntity.ok(userDTO);
    }
    @GetMapping("/admin/debug")
    public Object debugAuth(Authentication auth) {
        if (auth == null) {
            return "AUTH = NULL (chưa đăng nhập)";
        }
        return auth.getAuthorities();
    }


}