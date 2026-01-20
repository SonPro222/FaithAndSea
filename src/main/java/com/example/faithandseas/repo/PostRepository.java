package com.example.faithandseas.repo;

import com.example.faithandseas.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByArtworkId(Long artworkId);
    List<Post> findByCollectionId(Long collectionId);
    @Query("SELECT p FROM Post p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Post> findByTitleContainingIgnoreCase(@Param("keyword") String keyword);
    List<Post> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);
    List<Post> findByArtistId(Long artistId);
    @Query("SELECT DISTINCT p FROM Post p " +
            "LEFT JOIN p.artist a " +
            "LEFT JOIN Artwork aw ON aw.artist.id = a.id " +
            "WHERE p.title LIKE %:keyword% " +
            "OR a.name LIKE %:keyword% " +
            "OR aw.title LIKE %:keyword%")
    List<Post> searchPosts(@Param("keyword") String keyword);

}