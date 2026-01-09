package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    // Kiểm tra xem User đã Like mục tiêu này chưa (dựa trên targetId và targetType)
    boolean existsByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);

    // Xóa Like
    void deleteByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
}
