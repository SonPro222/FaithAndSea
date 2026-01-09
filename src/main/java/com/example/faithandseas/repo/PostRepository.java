package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    // Tìm kiếm bài viết theo tiêu đề hoặc nội dung (chứa từ khóa)
    List<Post> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);

    // Tìm kiếm bài viết dựa trên: Tiêu đề bài viết OR Tên họa sĩ OR Tên tác phẩm của họa sĩ đó
    @Query("SELECT DISTINCT p FROM Post p " +
            "LEFT JOIN p.artist a " +
            "LEFT JOIN Artwork aw ON aw.artist.id = a.id " +
            "WHERE p.title LIKE %:keyword% " +
            "OR a.name LIKE %:keyword% " +
            "OR aw.title LIKE %:keyword%")
    List<Post> searchPosts(@Param("keyword") String keyword);
}