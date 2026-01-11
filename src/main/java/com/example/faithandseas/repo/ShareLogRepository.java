package com.example.faithandseas.repo;

import com.example.faithandseas.entity.ShareLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShareLogRepository extends JpaRepository<ShareLog, Long> {
    long countByTargetIdAndTargetType(Long targetId, String targetType);

    // Lấy danh sách chi tiết các lượt share của một tác phẩm
    List<ShareLog> findAllByTargetIdAndTargetTypeOrderBySharedAtDesc(Long targetId, String targetType);

    // Báo cáo: Top các tác phẩm được chia sẻ nhiều nhất
    @Query("SELECT s.targetId, COUNT(s) as shareCount FROM ShareLog s " +
            "WHERE s.targetType = 'ARTWORK' GROUP BY s.targetId ORDER BY shareCount DESC")
    List<Object[]> findTopSharedArtworks();
}