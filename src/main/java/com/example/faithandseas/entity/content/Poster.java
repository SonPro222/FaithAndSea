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
@Table(name = "poster")
public class Poster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "main_title", nullable = false)
    private String mainTitle;

    @Column(name = "sub_title")
    private String subTitle;

    // Quan trọng: Định nghĩa cột này là LONGTEXT để khớp với MySQL
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "artist_name")
    private String artistName;
    @Column(name = "location")
    private String location;

    @Column(name = "event_time")
    private String eventTime;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // Các trường thẩm mỹ (Visual)
    @Column(name = "text_color")
    private String textColor; // Mặc định trong DB đã set, nhưng Java cứ map String là được

    @Column(name = "content_position")
    private String contentPosition;
}