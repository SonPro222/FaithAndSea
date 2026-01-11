package com.example.faithandseas.repo;

import com.example.faithandseas.entity.ViewLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ViewLogRepository extends JpaRepository<ViewLog, Long> {

    // 1. Đếm tổng lượt xem của tất cả Artwork
    long countByTargetType(String targetType);

    // 2. Đếm lượt xem của 1 Artwork cụ thể
    long countByTargetIdAndTargetType(Long targetId, String targetType);

    // 3. Đếm lượt xem của toàn bộ Artwork thuộc 1 Collection
    // Cần Join với bảng Artworks để lọc theo collectionId
    @Query("SELECT COUNT(v) FROM ViewLog v WHERE v.targetType = 'ARTWORK' AND " +
            "v.targetId IN (SELECT a.id FROM Artwork a WHERE a.collection.id = :collectionId)")
    long countViewsByCollectionId(@Param("collectionId") Long collectionId);
}