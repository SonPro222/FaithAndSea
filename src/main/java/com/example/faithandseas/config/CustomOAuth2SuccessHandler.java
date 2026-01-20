package com.example.faithandseas.config;

import com.example.faithandseas.entity.User; // Import Entity User của em
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserService userService;
    private final UserRepository userRepository; // Inject thêm Repo để check quyền nóng

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String avatar = oauth2User.getAttribute("picture");

        // 1. Lưu hoặc update user vào DB
        userService.processOAuthPostLogin(email, name, avatar);

        // 2. [QUAN TRỌNG] Cập nhật lại SecurityContext với quyền mới nhất từ DB
        // Đoạn này đảm bảo dù là lần đầu login hay vừa sửa DB, session cũng sẽ có quyền đúng ngay lập tức
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            Set<GrantedAuthority> authorities = new HashSet<>();
            // Giữ lại các quyền cũ của OAuth2 (nếu cần)
            authorities.addAll(oauth2User.getAuthorities());

            // Add quyền từ DB (ADMIN/USER)
            if (user.getRole() != null) {
                authorities.add(new SimpleGrantedAuthority(user.getRole()));
                System.out.println("DEBUG SuccessHandler: Đã cập nhật quyền nóng: " + user.getRole());
            } else {
                authorities.add(new SimpleGrantedAuthority("USER"));
            }

            // Tạo Authentication mới với quyền đã update
            OAuth2User newPrincipal = new DefaultOAuth2User(
                    authorities,
                    oauth2User.getAttributes(),
                    "email" // Key để lấy tên, thường là "email" hoặc "sub"
            );

            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                    newPrincipal,
                    authentication.getCredentials(),
                    authorities
            );

            // Gán ngược lại vào Context
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }

        getRedirectStrategy().sendRedirect(request, response, "http://localhost:5173");
    }
}