package com.example.faithandseas.dto;

import lombok.*;

import java.time.LocalDateTime;
@Data
public class UserDTO {
    private Long id;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String provider;
    private String providerId;
    private String role;
    private String status;
    private LocalDateTime createdAt;
}