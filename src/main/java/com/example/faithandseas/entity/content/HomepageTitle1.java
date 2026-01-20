package com.example.faithandseas.entity.content;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@Entity
@Table(name = "homepage_title_1") // Map đúng với tên bảng trong MySQL
public class HomepageTitle1 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "main_title", nullable = false)
    private String mainTitle;

    @Column(name = "sub_title")
    private String subTitle;
}