package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    // Kiểm tra xem User đã Like mục tiêu này chưa (dựa trên targetId và targetType)
    boolean existsByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);
    List<Like> findByUserId(Long userId);
    @Transactional
    void deleteByUserIdAndTargetIdAndTargetType(Long userId, Long targetId, String targetType);

    // Đếm số lượt like cho một tác phẩm (targetType thường là 'ARTWORK')
    long countByTargetIdAndTargetType(Long targetId, String targetType);
    List<Like> findByUserIdAndTargetType(Long userId, String targetType);
    // Lấy danh sách các bản ghi Like để biết ai đã like
    List<Like> findAllByTargetIdAndTargetType(Long targetId, String targetType);
}
