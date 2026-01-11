package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    // Lấy danh sách bình luận của một mục tiêu (Artwork/Post)
    List<Comment> findAllByTargetIdAndTargetTypeOrderByCreatedAtDesc(Long targetId, String targetType);

    // Đếm số bình luận để hiển thị ở trang danh sách
    long countByTargetIdAndTargetType(Long targetId, String targetType);
    List<Comment> findByTargetIdAndTargetType(Long targetId, String targetType);
}