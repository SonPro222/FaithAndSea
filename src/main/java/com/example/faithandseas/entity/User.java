package com.example.faithandseas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data @Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;
    @Column(name = "provider", nullable = false)
    private String provider;
    @Column(name = "provider_id")
    private String providerId;
    @Column(name = "role", nullable = false)
    private String role;
    @Column(name = "status", nullable = false)
    private String status = "ACTIVE";
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
//    @Column(name = "created_at")
//    private LocalDateTime createdAt;
}