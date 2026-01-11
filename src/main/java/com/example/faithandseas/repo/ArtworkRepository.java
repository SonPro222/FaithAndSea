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
    List<Artwork> findByArtistId(Long artistId);
    List<Artwork> findByCollectionId(Long collectionId);
    @Query("""
        SELECT a FROM Artwork a
        WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<Artwork> search(@Param("keyword") String keyword);
}