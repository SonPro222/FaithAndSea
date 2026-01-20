package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Artwork;
import com.example.faithandseas.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
    @Query("SELECT a FROM Artwork a WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Artwork> findByTitleContainingIgnoreCase(@Param("keyword") String keyword);
    List<Artwork> findTop5ByOrderByYearCreatedDesc();
    List<Artwork> findByArtistId(Long artistId);
    List<Artwork> findByCollectionId(Long collectionId);
    List<Artwork> findAllByOrderByYearCreatedDesc();
    @Query("""
        SELECT a FROM Artwork a
        WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<Artwork> search(@Param("keyword") String keyword);
    @Query("SELECT COALESCE(SUM(a.viewCount), 0) FROM Artwork a")
    Long getTotalSystemViews();
    List<Artwork> findByHeroDisplayOrderGreaterThanOrderByHeroDisplayOrderAsc(Integer order);
    List<Artwork> findByHeroDisplayOrderGreaterThanOrderByHeroDisplayOrderAscIdDesc(Integer order);

    // Thêm hàm tìm kiếm theo order để check trùng (dùng cho Bước 3)
    List<Artwork> findByHeroDisplayOrder(Integer order);
}