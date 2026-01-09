package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTargetIdAndTargetType(Long targetId, String targetType);
}