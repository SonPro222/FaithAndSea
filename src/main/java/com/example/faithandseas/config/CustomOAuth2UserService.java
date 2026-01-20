package com.example.faithandseas.config;

import com.example.faithandseas.entity.User;
import com.example.faithandseas.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");

        System.out.println("DEBUG: Đang xử lý login cho email: " + email); // LOG 1

        User user = userRepository.findByEmail(email).orElse(null);

        Set<GrantedAuthority> authorities = new HashSet<>();

        if (user != null) {
            System.out.println("DEBUG: Tìm thấy user trong DB. Role là: " + user.getRole()); // LOG 2
            if (user.getRole() != null) {
                authorities.add(new SimpleGrantedAuthority(user.getRole()));
                System.out.println("DEBUG: Đã add quyền " + user.getRole()); // LOG 3
            }
        } else {
            System.out.println("DEBUG: Không tìm thấy user trong DB!"); // LOG 4
            authorities.add(new SimpleGrantedAuthority("USER"));
        }

        authorities.addAll(oauth2User.getAuthorities());

        return new DefaultOAuth2User(
                authorities,
                oauth2User.getAttributes(),
                "email"
        );
    }
}